package com.xifeng.fxh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.mapper.ChannelActivityMapper;
import com.xifeng.fxh.service.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ChannelActivityIT {
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JwtTokenService tokens;
    @Autowired ChannelActivityMapper mapper;
    long terminal, otherTerminal;
    String token, promoterToken, unboundToken;
    String prefix;

    @BeforeEach
    void setup() {
        prefix = "channel-" + UUID.randomUUID().toString().substring(0, 8);
        long user = user("terminal", "-t");
        long other = user("terminal", "-o");
        long promoter = user("promoter", "-p");
        long unbound = user("promoter", "-u");
        terminal = terminal(user, "-t", "陕西省", "宝鸡市");
        otherTerminal = terminal(other, "-o", "陕西省", "西安市");
        jdbc.update("INSERT INTO promoter_info (user_id, promoter_code, terminal_id, status) VALUES (?, ?, ?, 'active')", promoter, prefix + "-p", terminal);
        token = tokens.createToken(user, "terminal");
        promoterToken = tokens.createToken(promoter, "promoter");
        unboundToken = tokens.createToken(unbound, "promoter");
    }

    @Test
    void listFiltersCountsAndPaginationUseSamePermissions() throws Exception {
        long first = activity("first", "profit", -1, 1, null, null, null, true, 1);
        activity("future", "bc", 1, 5, "陕西省", "宝鸡市", null, true, 2);
        activity("ended", "reverse", -5, -1, null, null, terminal, true, 3);
        activity("wrong-city", "profit", -1, 1, "陕西省", "西安市", null, true, 4);
        activity("wrong-terminal", "profit", -1, 1, null, null, otherTerminal, true, 5);
        activity("no-grant", "profit", -1, 1, null, null, null, false, 6);
        long hidden = activity("disabled", "profit", -1, 1, null, null, null, true, 7);
        jdbc.update("UPDATE channel_activity SET status = 'disabled' WHERE id = ?", hidden);
        long deleted = activity("deleted", "profit", -1, 1, null, null, null, true, 8);
        jdbc.update("UPDATE channel_activity SET deleted = 1 WHERE id = ?", deleted);
        jdbc.update("INSERT INTO channel_activity_award (activity_id,terminal_id,award_no,title) VALUES (?, ?, ?, '本门店奖励')", first, terminal, prefix + "-a1");
        jdbc.update("INSERT INTO channel_activity_award (activity_id,terminal_id,award_no,title) VALUES (?, ?, ?, '其他门店奖励')", first, otherTerminal, prefix + "-a2");
        jdbc.update("INSERT INTO channel_activity_award (activity_id,terminal_id,award_no,title,deleted) VALUES (?, ?, ?, '删除奖励',1)", first, terminal, prefix + "-a3");

        JsonNode list = list(token, "?pageSize=2");
        assertThat(list.at("/data/total").asInt()).isEqualTo(3);
        assertThat(list.at("/data/records").size()).isEqualTo(2);
        assertThat(list.at("/data/counts/all").asInt()).isEqualTo(3);
        for (String type : new String[]{"profit", "bc", "reverse"}) assertThat(list.at("/data/counts/" + type).asInt()).isEqualTo(1);
        assertThat(list.at("/data/records/0/id").asText()).isEqualTo(String.valueOf(first));
        assertThat(list.at("/data/records/0/awardCount").asInt()).isEqualTo(1);
        assertThat(list.at("/data/records/0/status").asText()).isEqualTo("ongoing");
        assertThat(list.at("/data/records/1/status").asText()).isEqualTo("upcoming");
        assertThat(list(token, "?pageSize=2&page=2").at("/data/records/0/status").asText()).isEqualTo("ended");
        JsonNode filtered = list(token, "?type=profit");
        assertThat(filtered.at("/data/total").asInt()).isEqualTo(1);
        assertThat(filtered.at("/data/counts/all").asInt()).isEqualTo(3);
        JsonNode detail = call(get("/api/fxh/v1/channel-activities/" + first).header("jwt", token));
        assertThat(detail.at("/data/rules").asText()).isEqualTo("规则\n<script>test</script>");
        assertThat(detail.at("/data/awardCount").asInt()).isEqualTo(1);
        assertThat(list(promoterToken, "").at("/data/total").asInt()).isEqualTo(3);
        assertThat(list(unboundToken, "").at("/data/total").asInt()).isZero();
    }

    @Test
    void rejectsUnauthorizedRequestsInvalidPagingAndDetailEnumeration() throws Exception {
        long secret = activity("secret", "profit", -1, 1, null, null, otherTerminal, true, 1);
        assertThat(call(get("/api/fxh/v1/channel-activities")).path("code").asInt()).isEqualTo(40102);
        for (String query : new String[]{"?page=0", "?pageSize=51", "?pageSize=0", "?type=invalid", "?page=abc"}) {
            assertThat(list(token, query).path("code").asInt()).isEqualTo(40001);
        }
        assertThat(list(token, "?page=2147483647").at("/data/records").size()).isZero();
        for (String id : new String[]{String.valueOf(secret), "9223372036854775807", "-1"}) {
            assertThat(call(get("/api/fxh/v1/channel-activities/" + id).header("jwt", token)).path("code").asInt()).isEqualTo(40001);
        }
    }

    @Test
    void disabledGrantsAndUnknownRegionDoNotGrantVisibility() throws Exception {
        long disabledGrant = activity("off", "profit", 0, 0, null, null, null, true, 1);
        jdbc.update("UPDATE channel_activity_terminal SET enabled = 0 WHERE activity_id = ?", disabledGrant);
        activity("region-required", "bc", 0, 0, "陕西省", "宝鸡市", null, true, 2);
        jdbc.update("UPDATE terminal_info SET province = NULL WHERE id = ?", terminal);
        assertThat(list(token, "").at("/data/total").asInt()).isZero();
    }

    private long user(String role, String suffix) {
        String code = prefix + suffix;
        jdbc.update("INSERT INTO sys_user(user_code,phone,password_hash,real_name,role,status) VALUES (?,?,'not-a-login-hash','test',?,'active')", code, code, role);
        return jdbc.queryForObject("SELECT id FROM sys_user WHERE user_code = ?", Long.class, code);
    }
    private long terminal(long user, String suffix, String province, String city) {
        jdbc.update("INSERT INTO terminal_info (user_id,terminal_code,terminal_name,province,city,status) VALUES (?,?,'测试门店',?,?,'active')", user, prefix + suffix, province, city);
        return jdbc.queryForObject("SELECT id FROM terminal_info WHERE user_id = ?", Long.class, user);
    }
    private long activity(String suffix, String type, int start, int end, String province, String city, Long target, boolean grant, int sort) {
        jdbc.update("INSERT INTO channel_activity(activity_code,title,type,start_date,end_date,scope_text,province,city,terminal_id,rules,sort_order,status) VALUES (?,?,?,DATE_ADD(CURRENT_DATE, INTERVAL ? DAY),DATE_ADD(CURRENT_DATE, INTERVAL ? DAY),'测试范围',?,?,?, ?,?,'active')",
                prefix + suffix, suffix, type, start, end, province, city, target, "规则\n<script>test</script>", sort);
        long id = jdbc.queryForObject("SELECT id FROM channel_activity WHERE activity_code = ?", Long.class, prefix + suffix);
        if (grant) jdbc.update("INSERT INTO channel_activity_terminal(activity_id,terminal_id) VALUES (?,?)", id, terminal);
        return id;
    }
    private JsonNode list(String jwt, String query) throws Exception {
        return call(get("/api/fxh/v1/channel-activities" + query).header("jwt", jwt));
    }
    private JsonNode call(MockHttpServletRequestBuilder request) throws Exception {
        return json.readTree(mvc.perform(request).andReturn().getResponse().getContentAsString());
    }
}

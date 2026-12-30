package com.xifeng.fxh.service;

import com.xifeng.fxh.common.ErrorCode;
import com.xifeng.fxh.exception.BizException;
import com.xifeng.fxh.interceptor.AuthContext;
import com.xifeng.fxh.mapper.ChannelActivityMapper;
import com.xifeng.fxh.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChannelActivityService {
    private final ChannelActivityMapper mapper;

    public ChannelActivityPageVO list(String type, int page, int pageSize) {
        if (!List.of("all", "profit", "bc", "reverse").contains(type)
                || page < 1 || pageSize < 1 || pageSize > 50) {
            throw new BizException(ErrorCode.PARAM_INVALID);
        }
        Long terminalId = mapper.selectTerminalId(AuthContext.getUserId());
        if (terminalId == null) return new ChannelActivityPageVO(List.of(), 0, page, pageSize, new ChannelActivityCountsVO());
        ChannelActivityCountsVO counts = mapper.selectCounts(terminalId);
        long total = switch (type) {
            case "profit" -> counts.getProfit();
            case "bc" -> counts.getBc();
            case "reverse" -> counts.getReverse();
            default -> counts.getAll();
        };
        List<ChannelActivityVO> records = mapper.selectActivities(terminalId, type, ((long) page - 1) * pageSize, pageSize);
        return new ChannelActivityPageVO(records, total, page, pageSize, counts);
    }

    public ChannelActivityVO detail(Long id) {
        Long terminalId = mapper.selectTerminalId(AuthContext.getUserId());
        ChannelActivityVO result = terminalId == null || id < 1 ? null : mapper.selectDetail(terminalId, id);
        if (result == null) throw new BizException(ErrorCode.PARAM_INVALID, "活动不存在或无权查看");
        return result;
    }
}

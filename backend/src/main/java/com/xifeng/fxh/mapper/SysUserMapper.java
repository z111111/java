package com.xifeng.fxh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xifeng.fxh.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.xifeng.fxh.vo.UserInfoVO;

/**
 * 用户主表 Mapper（本轮仅声明基础 CRUD，不写业务查询）
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    @Select("""
            SELECT u.id AS user_id, u.user_code, u.phone, u.real_name, u.role, u.agreement_version,
                   CASE WHEN u.role = 'terminal' THEN t.org_name ELSE p.org_name END AS org_name,
                   CASE WHEN u.role = 'terminal' THEN t.terminal_name END AS terminal_name,
                   CASE WHEN u.role = 'promoter' THEN d.dealer_name END AS dealer_name
            FROM sys_user u
            LEFT JOIN terminal_info t ON t.user_id = u.id AND t.deleted = 0
            LEFT JOIN promoter_info p ON p.user_id = u.id AND p.deleted = 0
            LEFT JOIN base_dealer d ON d.id = p.dealer_id AND d.deleted = 0
            WHERE u.id = #{userId} AND u.deleted = 0 AND u.status = 'active'
            """)
    UserInfoVO selectUserInfo(Long userId);
}

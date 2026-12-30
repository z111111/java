package com.xifeng.fxh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xifeng.fxh.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.xifeng.fxh.vo.UserInfoVO;
import java.time.LocalDateTime;

/**
 * 用户主表 Mapper，业务 SQL 统一维护在 XML。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    UserInfoVO selectUserInfo(@Param("userId") Long userId);

    SysUser selectByPhone(@Param("phone") String phone);

    SysUser selectForPasswordReset(@Param("phone") String phone);

    Long selectTokenVersion(@Param("userId") Long userId);

    int resetPassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    int updateLoginInfo(@Param("userId") Long userId, @Param("now") LocalDateTime now,
                        @Param("ip") String ip);
}

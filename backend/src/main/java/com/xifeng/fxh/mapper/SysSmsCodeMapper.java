package com.xifeng.fxh.mapper;

import com.xifeng.fxh.entity.SysSmsCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysSmsCodeMapper {
    int insertCode(SysSmsCode code);
    SysSmsCode selectLatestForUpdate(@Param("phone") String phone, @Param("scene") String scene);
    int consume(@Param("id") Long id);
}

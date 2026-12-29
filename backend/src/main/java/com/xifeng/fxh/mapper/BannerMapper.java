package com.xifeng.fxh.mapper;

import com.xifeng.fxh.vo.BannerVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BannerMapper {
    List<BannerVO> selectVisible();
}

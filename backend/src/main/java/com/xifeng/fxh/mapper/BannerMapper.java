package com.xifeng.fxh.mapper;

import com.xifeng.fxh.vo.BannerVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface BannerMapper {
    @Select("""
            SELECT id, title, image_url FROM home_banner
            WHERE deleted = 0 AND status = 'active'
              AND (start_time IS NULL OR start_time <= CURRENT_TIMESTAMP)
              AND (end_time IS NULL OR end_time > CURRENT_TIMESTAMP)
            ORDER BY sort_order ASC, id ASC
            """)
    List<BannerVO> selectVisible();
}

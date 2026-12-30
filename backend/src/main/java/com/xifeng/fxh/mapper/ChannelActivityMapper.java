package com.xifeng.fxh.mapper;

import com.xifeng.fxh.vo.ChannelActivityVO;
import com.xifeng.fxh.vo.ChannelActivityCountsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ChannelActivityMapper {
    Long selectTerminalId(@Param("userId") Long userId);
    ChannelActivityCountsVO selectCounts(@Param("terminalId") Long terminalId);
    List<ChannelActivityVO> selectActivities(@Param("terminalId") Long terminalId,
            @Param("type") String type, @Param("offset") long offset, @Param("pageSize") int pageSize);
    ChannelActivityVO selectDetail(@Param("terminalId") Long terminalId, @Param("id") Long id);
}

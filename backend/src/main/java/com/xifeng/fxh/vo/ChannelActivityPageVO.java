package com.xifeng.fxh.vo;

import java.util.List;

public record ChannelActivityPageVO(List<ChannelActivityVO> records, long total, int page,
                                    int pageSize, ChannelActivityCountsVO counts) {}

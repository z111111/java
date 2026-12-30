package com.xifeng.fxh.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ChannelActivityVO {
    private String id;
    private String title;
    private String type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String scopeText;
    private String status;
    private long awardCount;
    private String rules;
}

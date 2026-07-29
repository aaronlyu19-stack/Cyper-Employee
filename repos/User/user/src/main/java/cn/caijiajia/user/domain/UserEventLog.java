package cn.caijiajia.user.domain;

import lombok.Data;

import java.util.Date;

@Data
public class UserEventLog {
    private Long id;
    private String uid;
    private String mobile;
    private String event;
    private String eventInfo;
    private Date eventAt;
    private Date createdAt;
    private Date updatedAt;
}

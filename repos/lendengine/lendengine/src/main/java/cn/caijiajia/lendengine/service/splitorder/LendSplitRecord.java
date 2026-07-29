package cn.caijiajia.lendengine.service.splitorder;

import lombok.Data;

import java.util.Date;

@Data
public class LendSplitRecord {

    private Integer id;

    private String token;

    private String bizSerial;

    private String uid;

    private Date updatedAt;

    private Date createdAt;

    private String splitResult;
}

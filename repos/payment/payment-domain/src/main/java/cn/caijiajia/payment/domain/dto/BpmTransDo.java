package cn.caijiajia.payment.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BpmTransDo {

    private Integer id;

    private String bizDimension;

    private String bizSerial;

    private String bizOwner;

    private String bpmProcessKey;

    private String bpmOrderNo;

    private String bpmStatus;

    private String submitStatus;

    private Date submitAt;

    private Date finshedAt;

    private Date createdAt;

    private Date updatedAt;

}

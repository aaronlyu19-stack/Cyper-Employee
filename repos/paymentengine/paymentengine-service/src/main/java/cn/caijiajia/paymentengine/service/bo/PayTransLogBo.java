package cn.caijiajia.paymentengine.service.bo;

import lombok.*;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/10 13:52
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayTransLogBo {

    private Integer id;

    private String payType;

    private String bizSerial;

    private String uid;

    private String payParameter;

    private Integer amount;

    private String payId;

    private String status;

    private String result;

    private String message;

    private String payAccount;

    private Date createdAt;

    private Date updatedAt;
}

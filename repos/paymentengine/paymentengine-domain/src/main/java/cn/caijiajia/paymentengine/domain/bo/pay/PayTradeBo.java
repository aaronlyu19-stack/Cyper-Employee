package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import lombok.Data;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @create 2019-01-30 15:59
 */
@Data
public class PayTradeBo {

    private Long id;

    //业务流⽔号,外部传入
    private String bizSerial;

    //前置业务流水号,外部传入
    private String frontBizNo;

    //提交编号,内部⽣成
    private String payTradeNo;

    private String uid;

    //交易业务类型
    private String payBizType;

    //下游系统流水号
    private String backendBizNo;

    private String requestSource;

    private Long amount;

    private String payInfo;

    //处理状态
    private PayTradeHandleStatus handleStatus;

    //处理描述
    private String handleDesc;

    //扩展信息
    private String extField;

    private Date handleTime;

    private String payDigest;
}

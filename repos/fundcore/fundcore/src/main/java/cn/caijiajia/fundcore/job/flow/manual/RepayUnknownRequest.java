package cn.caijiajia.fundcore.job.flow.manual;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;

/**
 * @author liuhai
 * @Date : 2023/10/19
 */
@Setter
@Getter
@NoArgsConstructor
public class RepayUnknownRequest {
    //入参数配置三种模式 1.传入订单列表修复,支持单个或多个订单 2.传入具体bank 3.不传，相当于当前应用下所有bank处理
    private String model;
    //订单列表
    private List<String> bizSerialNoList;
    //资方
    private String bank;
    //流水号前值
    private String beforeSerialNo;
    //流水号后值
    private String afterSerialNo;
    //类型
    private String transtype;
}

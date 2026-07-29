package cn.caijiajia.lendengine.service.logmonitor;

import lombok.*;

/**
 * 借款方案记录
 *
 * @author gyk
 * @date 2022/12/1 4:23 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanRecordInfo {

    //用户编码
    private String uid;

    //借款生命周期
    private String loanlifetoken;

    //输出产品方案的时间
    private String createdate;

    //业务类型
    private String biztype;

    //是否走兜底方案(1执行 0没执行)
    private String exelastplan;

    //执行产品方案耗时(ms)
    private String execost;

    //最终输出的产品方案key
    private String finallendplankey;

    //最终输出的产品方案名称
    private String finallendplanname;

    //经营计划key
    private String plankey;

    //经营计划版本
    private String planversion;

    //还款方式列表
    private String repaywaylist;

    //推荐还款方式
    private String recommendrepayway;

    //分期列表
    private String stagelist;

    //推荐分期
    private String recommendstage;

    //方案借款金额下限
    private String minlendamount;

    //方案借款金额上限
    private String maxlendamount;

    //用户可用额度
    private String availablelimit;

    //方案详情key
    private String lendplandetailkey;

    //是否从缓存中获取(1是 0不是)
    private String cachetag;

    //新老借款方案(1新 0旧)
    private String newstrategies;
}

package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * 分区确认协议分组结果 BO（REQ-35108）。
 * <p>
 * 费用分区（息费明示表）与协议分区（其余借款协议）各一份按资方分组列表，
 * 供分区确认弹窗分别组装两个分区使用。
 *
 * @author huanghao
 */
@Getter
public class SeparatePartition {

    /** 费用分区（第一步）按资方分组协议 */
    private final List<PbcAgreementResp.LenderAgreementV3> costLenders = new ArrayList<>();

    /** 协议分区（第二步）按资方分组协议 */
    private final List<PbcAgreementResp.LenderAgreementV3> loanLenders = new ArrayList<>();
}

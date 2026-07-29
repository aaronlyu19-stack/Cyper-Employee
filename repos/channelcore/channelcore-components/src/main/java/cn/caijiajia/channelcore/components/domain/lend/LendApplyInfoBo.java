package cn.caijiajia.channelcore.components.domain.lend;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.constants.enums.ContractStatusEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ApiModel("借款申请请求对象")
public class LendApplyInfoBo extends BaseInfoBo {

    @ApiModelProperty("借款流水号")
    private String lendSerial;

    @ApiModelProperty("借款信息")
    private UserLendInfoBO userLendInfo;

    /**
     * 卡信息列表
     */
    private UserCardInfoBo userCardInfo;

    @ApiModelProperty("协议信息列表")
    private List<ContractInfoBO> contractSnapshots;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("授信状态：INIT(提交成功),PROCESSING(提交处理中),SUBMIT_SUCCESS(提交审核成功),AUDITING(审核中),ACCEPT(审核通过),FAIL(处理失败),FINISH(处理完成)")
    private LendSubmitStatusEnum submitStatus;

    @ApiModelProperty("协议同步状态：NOT_SUBMIT(未提交),PROCESSING(提交处理中),SYNC_SUCCESS(协议同步成功),SYNC_FAILURE(协议同步失败)")
    private ContractStatusEnum contractStatusEnum;

    private List<FileInfoBo> fileInfoBoList;

    private LendSyncAuditResultBO lendSyncAuditResultBO;

    private String sceneCode;

    private String scenePeriod;

    /**
     * 子订单信息
     */
    private List<SubStageOrderInfo> stageOrderInfoList;

}



package cn.caijiajia.lendengine.lendcommonservice.service.dingnotice;

import cn.caijiajia.lendengine.common.bo.dingnotice.DingFundScheduleBasicConfigBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.FundScheduleDingNoticeConfBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.LendFuseConfigNoticeBo;
import cn.caijiajia.lendengine.common.constant.DataOperationType;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import com.dingtalk.api.request.OapiRobotSendRequest;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.lendengine.lendcommonservice.service.dingnotice
 * @BelongsProject: lendengine
 * @Description：资金管理平台->放款管理→资金熔断管理 / 资金管理平台->放款管理→资金延迟放款管理
 * @date 2023-11-09 15:50
 * @Version 1.0
 */
@Service
public class LendFuseHoldConfigDingNoticeService extends AbstractDingNoticeBaseService<DingFundScheduleBasicConfigBo> {

    @Override
    public OapiRobotSendRequest.Markdown buildMarkDownTemplate(DingFundScheduleBasicConfigBo dingNoticeInfoBo) {
        return operationTemplateMarkdownRouter(dingNoticeInfoBo);
    }

    public OapiRobotSendRequest.Markdown operationTemplateMarkdownRouter(DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo) {
        OapiRobotSendRequest.Markdown markdown = new OapiRobotSendRequest.Markdown();
        DataOperationType operationTypeEnum = dingFundScheduleBasicConfigBo.getOperationType();
        switch (operationTypeEnum) {
            case INSERT:
                buildLendFuseConfigAddNotice(dingFundScheduleBasicConfigBo, markdown);
                break;
            case UPDATE:
                buildLendFuseConfigUpdateNotice(dingFundScheduleBasicConfigBo, markdown);
                break;
            default:
                break;
        }
        return markdown;
    }


    /**
     * 构建静态排期修改钉钉通知模板
     *
     * @param dingFundScheduleBasicConfigBo
     * @param markdown
     */
    private void buildLendFuseConfigUpdateNotice(DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo, OapiRobotSendRequest.Markdown markdown) {

        String title = "修改" + dingFundScheduleBasicConfigBo.getOperationTitle() + "通知";
        markdown.setTitle(title);
        String dingNoticeHeadText = DingNoticeBaseBo.dingNoticeHeadText(dingFundScheduleBasicConfigBo);
        FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo = dingFundScheduleBasicConfigBo.getFundScheduleDingNoticeConfBo();
        LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = dingFundScheduleBasicConfigBo.getAfterLendFuseConfigNoticeBo();
        LendFuseConfigNoticeBo beforeLendFuseConfigNoticeBo = dingFundScheduleBasicConfigBo.getBeforeLendFuseConfigNoticeBo();

        String text = "### " + dingNoticeHeadText + " \n  " +
                "#### **" + beforeLendFuseConfigNoticeBo.getAssetId() + "**  \n ";
        if (Objects.nonNull(afterLendFuseConfigNoticeBo.getFreezeTime()) && !beforeLendFuseConfigNoticeBo.getFreezeTime().equals(afterLendFuseConfigNoticeBo.getFreezeTime())) {
            text += "> **冷静期**：修改前：" + beforeLendFuseConfigNoticeBo.getFreezeTime() + " 修改后：" +
                    "<font color=\"#FF0000\">" + afterLendFuseConfigNoticeBo.getFreezeTime() + "</font>" +
                    "  \n  ";
        }
        if (Objects.nonNull(afterLendFuseConfigNoticeBo.getHoldStatus()) && !afterLendFuseConfigNoticeBo.getHoldStatus().equals(beforeLendFuseConfigNoticeBo.getHoldStatus())) {
            String afterHoldStatus = "0".equals(afterLendFuseConfigNoticeBo.getHoldStatus()) ? "正常推单" : "关闭推单";
            String beforeHoldStatus = "0".equals(beforeLendFuseConfigNoticeBo.getHoldStatus()) ? "正常推单" : "关闭推单";
            text += "> **开关状态**：修改前：" + beforeHoldStatus + " 修改后：" +
                    "<font color=\"#FF0000\">" + afterHoldStatus + "</font>" +
                    "  \n  ";
        }
        if (Objects.nonNull(afterLendFuseConfigNoticeBo.getFuseStatus()) && !afterLendFuseConfigNoticeBo.getFuseStatus().equals(beforeLendFuseConfigNoticeBo.getFuseStatus())) {
            String afterFuseStatus = "0".equals(afterLendFuseConfigNoticeBo.getFuseStatus()) ? "打开路由" : "关闭路由";
            String beforeFuseStatus = "0".equals(beforeLendFuseConfigNoticeBo.getFuseStatus()) ? "打开路由" : "关闭路由";
            text += "> **开关状态**：修改前：" + beforeFuseStatus + " 修改后：" +
                    "<font color=\"#FF0000\">" + afterFuseStatus + "</font>" +
                    "  \n  ";
        }
        if (Objects.nonNull(afterLendFuseConfigNoticeBo.getReleaseLimitTotal()) && !afterLendFuseConfigNoticeBo.getReleaseLimitTotal().equals(beforeLendFuseConfigNoticeBo.getReleaseLimitTotal())) {
            text += "> **小批量放款（万元）**：修改前：" + beforeLendFuseConfigNoticeBo.getReleaseLimitTotal() + " 修改后：" +
                    "<font color=\"#FF0000\">" + afterLendFuseConfigNoticeBo.getReleaseLimitTotal() + "</font>" +
                    "  \n  ";
        }
        if (Objects.nonNull(afterLendFuseConfigNoticeBo.getReleaseOrderTotal()) && !afterLendFuseConfigNoticeBo.getReleaseOrderTotal().equals(beforeLendFuseConfigNoticeBo.getReleaseOrderTotal())) {
            text += "> **小批量订单放款（单）**：修改前：" + beforeLendFuseConfigNoticeBo.getReleaseOrderTotal() + " 修改后：" +
                    "<font color=\"#FF0000\">" + afterLendFuseConfigNoticeBo.getReleaseOrderTotal() + "</font>" +
                    "  \n  ";
        }
        if (CollectionUtils.isNotEmpty(afterLendFuseConfigNoticeBo.getReserveTimes())) {
            // 拼接变更前的预约时间段
            StringBuilder beforeReserveTimes = new StringBuilder();
            if (CollectionUtils.isNotEmpty(beforeLendFuseConfigNoticeBo.getReserveTimes())) {
                for (LendFuseConfigReq.DatePeriod datePeriod : beforeLendFuseConfigNoticeBo.getReserveTimes()) {
                    beforeReserveTimes.append(datePeriod.getBeginDate()).append("-").append(datePeriod.getEndDate()).append("  \n  ");
                }
            }

            // 拼接变更后的预约时间段
            StringBuilder afterReserveTimes = new StringBuilder();
            if (CollectionUtils.isNotEmpty(afterLendFuseConfigNoticeBo.getReserveTimes())) {
                for (LendFuseConfigReq.DatePeriod datePeriod : afterLendFuseConfigNoticeBo.getReserveTimes()) {
                    if (Objects.nonNull(datePeriod.getBeginDate())) {
                        afterReserveTimes.append(datePeriod.getBeginDate()).append("-").append(datePeriod.getEndDate()).append("  \n  ");
                    }
                }
            }
            text += "> **预约时间段**：" + "  \n  修改前：  \n  " + beforeReserveTimes.toString()
                    + " 修改后：  \n  "
                    + "<font color=\"#FF0000\">" + afterReserveTimes.toString() + "</font>"
                    + "  \n  ";
        }
        text += "> ----------------------------------- \n" +
                "[点击可查看详情]" + "(" + fundScheduleDingNoticeConfBo.getLendFuseConfigUrl() + ")";
        markdown.setText(text);
    }

    /**
     * 构建资金熔断管理新增钉钉通知模板
     *
     * @param dingFundScheduleBasicConfigBo
     * @param markdown
     */
    private void buildLendFuseConfigAddNotice(DingFundScheduleBasicConfigBo dingFundScheduleBasicConfigBo, OapiRobotSendRequest.Markdown markdown) {
        String title = "新增" + dingFundScheduleBasicConfigBo.getOperationTitle() + "通知";
        markdown.setTitle(title);
        String dingNoticeHeadText = DingNoticeBaseBo.dingNoticeHeadText(dingFundScheduleBasicConfigBo);
        FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo = dingFundScheduleBasicConfigBo.getFundScheduleDingNoticeConfBo();
        LendFuseConfigNoticeBo afterLendFuseConfigNoticeBo = dingFundScheduleBasicConfigBo.getAfterLendFuseConfigNoticeBo();
        String text = "### " + dingNoticeHeadText + " \n  " +
                "#### **" + afterLendFuseConfigNoticeBo.getAssetId() + "**  \n  " +
                ">**资金方名称**：" + afterLendFuseConfigNoticeBo.getAssetId() + "  \n  " +
                ">**冷静期**：" + afterLendFuseConfigNoticeBo.getFreezeTime() + "  \n  ";
        if (CollectionUtils.isNotEmpty(afterLendFuseConfigNoticeBo.getReserveTimes())) {
            // 拼接预约时间段
            StringBuilder afterReserveTimes = new StringBuilder();
            if (CollectionUtils.isNotEmpty(afterLendFuseConfigNoticeBo.getReserveTimes())) {
                for (LendFuseConfigReq.DatePeriod datePeriod : afterLendFuseConfigNoticeBo.getReserveTimes()) {
                    if (Objects.nonNull(datePeriod.getBeginDate())) {
                        afterReserveTimes.append(datePeriod.getBeginDate()).append("-").append(datePeriod.getEndDate()).append("  \n  ");
                    }
                }
            }
            text += "> **预约时间段**：" + afterReserveTimes.toString() + "  \n  ";
        }
        text += "> ----------------------------------- \n" +
                "[点击可查看详情]" + "(" + fundScheduleDingNoticeConfBo.getLendFuseConfigUrl() + ")";
        markdown.setText(text);
    }
}

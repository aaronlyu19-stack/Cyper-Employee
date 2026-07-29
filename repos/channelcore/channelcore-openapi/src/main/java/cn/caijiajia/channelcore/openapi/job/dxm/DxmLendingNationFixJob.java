package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.DxmFixDataConfig;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 度小满贷中民族修复
 *
 * @author wuxiaoxing
 * @date 2024/7/29 16:35
 */
@JobInfo
@Slf4j
public class DxmLendingNationFixJob extends JobExecutor {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;

    @Autowired
    private Configs configs;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    /**
     * 执行作业逻辑。
     * 根据传入的外部数据（externalData）决定执行哪种处理逻辑：按页处理或按配置处理。
     * 如果externalData为空，则视为处理成功并返回。
     *
     * @param externalData 外部数据，用于传递作业执行的特定参数。
     * @return JobResult 作业执行结果，包含结果代码和消息。
     */
    @Override
    public JobResult execute(String externalData) {
        // 检查外部数据是否为空，如果为空，则认为作业执行成功。
        if (StringUtils.isEmpty(externalData)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE
                    , JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 解析外部数据为JSONObject，以获取处理类型和其他可能的参数。
        JSONObject params = JSON.parseObject(externalData);

        // 判断处理类型是否为"fixByPage"，如果是，则按页处理；否则，按配置处理。
        if (params.containsKey("type") && "fixByPage".equals(params.getString("type"))) {
            // 根据参数中的pageNum和pageSize进行按页处理，如果参数缺失，则使用默认值。
            dealByPage(params.containsKey("pageNum") ? (Integer) params.get("pageNum") : 0, params.containsKey("pageSize") ? (Integer) params.get("pageSize") : 500);
        } else {
            // 如果处理类型不是"fixByPage"，则按配置进行处理。
            dealByConfig();
        }

        // 作业处理完成后，返回成功结果。
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }


    private void dealByConfig() {
        DxmFixDataConfig dxmFixDataConfig = configs.getDxmFixDataConfig();
        if (Objects.isNull(dxmFixDataConfig.getFixNation()) || MapUtils.isEmpty(dxmFixDataConfig.getFixNation().getNationMap())) {
            return;
        }

        if (MapUtils.isNotEmpty(dxmFixDataConfig.getFixNation().getUidListMap())) {
            dxmFixDataConfig.getFixNation().getNationMap().forEach((k, v) -> {
                if (dxmFixDataConfig.getFixNation().getUidListMap().containsKey(k)) {
                    dxmFixDataConfig.getFixNation().getUidListMap().get(k).forEach(uid -> {
                        // 构建用户申请信息保存请求
                        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                                .uid(uid)
                                .nation(v)
                                .build();
                        // 调用远程服务保存用户申请信息
                        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, null);
                    });
                }
            });
        }

        if (MapUtils.isNotEmpty(dxmFixDataConfig.getFixNation().getCuidListMap())) {
            dxmFixDataConfig.getFixNation().getNationMap().forEach((k, v) -> {
                if (dxmFixDataConfig.getFixNation().getCuidListMap().containsKey(k)) {
                    dxmFixDataConfig.getFixNation().getCuidListMap().get(k).forEach(cuid -> {
                        UserApply userApplyPassByCuid = userApplyWrapMapper.getUserApplyPassByCuid(cuid, SystemConstant.DXM_ROUTENAME);
                        if (Objects.nonNull(userApplyPassByCuid)) {
                            // 构建用户申请信息保存请求
                            UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                                    .uid(userApplyPassByCuid.getUid())
                                    .nation(v)
                                    .build();
                            // 调用远程服务保存用户申请信息
                            applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, null);
                        }
                    });
                }
            });
        }


    }


    private void dealByPage(Integer pageNum, Integer pageSize) {
        PageMethod.startPage(pageNum, pageSize);
        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLendOrdersByChannel(SystemConstant.DXM_ROUTENAME);
        log.info("dxmLendingNationFixJob : pageNum {},pageSize {} ; querySize {}", pageNum, pageSize, lendOrderList.size());
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            for (LendOrder lendOrder : lendOrderList) {
                // 调用远程服务，查询用户申请信息
                List<UserApplyInfoResp> userApplyInfo = customerCenterGrayService.getUserApplyInfo(lendOrder.getChannel(),lendOrder.getUid());
                if (CollectionUtils.isNotEmpty(userApplyInfo)) {
                    UserApplyInfoResp userApplyInfoResp = userApplyInfo.get(0);
                    String nation = userApplyInfoResp.getNation();
                    if ("CHN".equals(nation)) {
                        UserApplyLog userApplyLogByUidLatest = userApplyLogWrapMapper.getUserApplyLogByUidLatest(lendOrder.getUid(), SystemConstant.DXM_ROUTENAME);
                        if (Objects.nonNull(userApplyLogByUidLatest) && StringUtils.isNotBlank(userApplyLogByUidLatest.getApplyInfo())) {
                            String dcOCREthnicity = (String) JSONPath.read(userApplyLogByUidLatest.getApplyInfo(), "$.extendData.originRequest.data.bizMsg.expanding.dcOCREthnicity");
                            if (StringUtils.isNotBlank(dcOCREthnicity) && !"-9999".equals(dcOCREthnicity)) {
                                // 构建用户申请信息保存请求
                                UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                                        .uid(userApplyInfoResp.getUid())
                                        .nation(dcOCREthnicity)
                                        .build();
                                // 调用远程服务保存用户申请信息
                                applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, null);
                            }
                        }
                    }
                }
            }
            dealByPage(pageNum + 1, pageSize);
        }
    }

}

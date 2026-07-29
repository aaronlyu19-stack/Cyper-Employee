package cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage;

import cn.caijiajia.hbloandeal.bo.BizTypeFixBo;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.contants.ComponentConstant;
import cn.caijiajia.hbloandeal.lend.layout.PageLayoutLendInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cms.PageLayoutService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.service.lendv3.LendV3Resolver;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.TryLendV3Service;
import cn.caijiajia.hbloandeal.service.lendv4.DeadLineIntercept;
import cn.caijiajia.hbloandeal.service.lendv4.OnlineLendService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.constant.BizTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


@Slf4j
@Service
public class TryLendManage {

    @Autowired
    private TryLendV3Service tryLendV3Service;

    @Resource(name = "lendV2CacheService")
    private LendV2CacheService cacheService;

    @Autowired
    private AfterTryLendManage afterTryLendManage;

    @Autowired
    private LendH5Manage lendH5Manage;

    @Autowired
    private OnlineLendService onlineLendService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private LendV3Resolver lendV3Resolver;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private DeadLineIntercept deadLineIntercept;

    @Autowired
    private PageLayoutService pageLayoutService;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigService switchConfigService;

    /**
     * 借款第一步总入口
     * <p>
     * 背景：hb,hb_cash,hb_pay App内部版本号<=1050954 强制升级
     */
    public TryLendV2Resp tryLend(TryLendV2Req req) {

        long startTime = System.currentTimeMillis();

        // 处理获取轻重标识
        lendV3Resolver.dealAccountType(req, recordService.queryRecord());

        // 客户端的某些借款链接中并没有配置bizType，此时需要给定默认值；
        dealDefaultBizType(req);

        log.debug("trylend耗时前序逻辑,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - startTime);
        // 借款4.0
        if (tryLendV4Manage.hitLendV4Gray(null, req.getAccountType(), req.getScene())) {
            log.debug("trylend耗时版本判断,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - startTime);
            TryLendV2Resp resp = tryLendV3Service.tryLend(req);
            return trackEvents(req,
                    afterTryLendManage.processExecution(req,
                            lendH5Manage.resolveLendProcess(resp, req)));
        }

        // 强制升级拦截弹框
        return trackEvents(req, TryLendV2Resp.builder()
                .confirmInfo(deadLineIntercept.buildMainIntercept())
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .accountType(req.getAccountType())
                .build());
    }


    /**
     * 处理默认业务类型。
     * 当请求中的业务类型为空时，设置默认业务类型为“BALANCE_TRANSFER”。
     *
     * @param req 请求对象，包含可能需要设置默认业务类型的业务请求信息。
     */
    private void dealDefaultBizType(TryLendV2Req req) {
        // 重资产兼容体验金传入bizType为空/错误场景,通过配置规则中配置对应标签控制，如果命中对应标签则给对应的bizType
        BizTypeFixBo bizTypeFixBo = configs.getBizTypeFixBo();
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType()) && BooleanUtils.isTrue(bizTypeFixBo.getFixFlag()) && StringUtils.isNotBlank(bizTypeFixBo.getBizType())) {
            req.setBizType(bizTypeFixBo.getBizType());
        }

        // 检查请求的业务类型是否为空，若为空则设置默认业务类型
        if (StringUtils.isBlank(req.getBizType())) {
            req.setBizType(BizTypeEnum.CASH.name());
        }
    }

    /**
     * 三代埋点加工
     *
     * @param req  请求对象，包含借贷信息以及账户类型等
     * @param resp 响应对象，用于返回包括事件埋点在内的借贷响应
     * @return 更新后的响应对象，包含事件埋点和可能的页面布局
     */
    private TryLendV2Resp trackEvents(TryLendV2Req req, TryLendV2Resp resp) {
        try {
            long startTime = System.currentTimeMillis();
            if (BooleanUtils.isNotTrue(thirdGenerationTrack(req.getLendProcessVersion()))) {
                return resp;
            }
            // 返回响应赋值
            if (null != resp && StringUtil.isNullOrEmpty(resp.getAccountType())) {
                resp.setAccountType(req.getAccountType());
            }
            // 根据账户类型查询页面信息
            PageLayoutLendInfo layoutResp;
            if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())) {
                layoutResp = pageLayoutService.doQueryPageInfo(ComponentConstant.PAGE_SCENE_LEND,
                        ComponentConstant.PAGE_CATEGORY_HEAVY_LEND_TRIAL_SCHEMA, req.getLendProcessVersion());
            } else {
                layoutResp = pageLayoutService.doQueryPageInfo(ComponentConstant.PAGE_SCENE_LEND,
                        ComponentConstant.PAGE_CATEGORY_LIGHT_LEND_TRIAL_SCHEMA, req.getLendProcessVersion());
            }

            // 如果成功获取到页面布局，则更新响应对象
            if (layoutResp != null && null != resp) {
                // 将事件信息添加到响应对象中
                if (!switchConfigService.timeBetterSwitch(SwitchConfigService.TB_TL_REMOVE_ENENTS)) {
                    resp.setEvents(layoutResp.getEvents());
                }
                resp.setLayoutCode(layoutResp.getLayoutCode());
                resp.setLayoutVersion(layoutResp.getLayoutVersion());
                // 缓存页面布局，供后续试算使用
                cacheService.cacheLendLayoutInfo(req.getLoanLifeToken(), layoutResp.getLendLayoutComponentList());
            }
            log.debug("trylend耗时布局逻辑,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - startTime);
            // 返回更新后的响应对象
            return resp;
        } catch (Exception e) {
            log.warn("借款第一步构建三代埋点异常");
            return resp;
        }
    }

    /**
     * 判断是否是第三代跟踪系统
     * 本方法用于判断给定的贷款流程版本是否属于第三代跟踪系统版本
     * 第三代跟踪系统版本特指贷款流程版本为V4或V5的情况
     *
     * @param lendProcessVersion 贷款流程版本号，用于判断是否属于第三代跟踪系统
     * @return 如果贷款流程版本为V4或V5，则返回true，表示是第三代跟踪系统；否则返回false
     */
    public boolean thirdGenerationTrack(String lendProcessVersion) {
        // 检查贷款流程版本是否为V4或V5，如果是，则认为是第三代跟踪系统
        if (CommonConstants.LEND_PROCESS_VERSION_V4.equals(lendProcessVersion)
                || CommonConstants.LEND_PROCESS_VERSION_V5.equals(lendProcessVersion)) {
            return true;
        }
        // 如果贷款流程版本不是V4或V5，则认为不是第三代跟踪系统
        return false;
    }


}

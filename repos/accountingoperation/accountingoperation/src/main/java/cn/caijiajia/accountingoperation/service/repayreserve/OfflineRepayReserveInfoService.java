package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SyncReserveInfoExternalData;
import cn.caijiajia.accountingoperation.bo.reserverepay.ReserveFlowMigrateConfigBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveMigrateGrayEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveMigrateLevelEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveDetailReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.OfflineReserveConstants;
import cn.caijiajia.accountingoperation.constant.SyncTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveInfoMapper;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.remittance.OrderInfoService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.enums.AccountAdjust;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TradeType;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.feignclient.OfflineReserveRepayClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.Constants.BATCH_RETRY_PARAM_ERR;

/**
 * 核心预约线下还款接口迁移
 */
@Service
@Slf4j
public class OfflineRepayReserveInfoService {

    //过滤出让预出让的标签列表
    private static final List<String> FILTER_TERM_TAGS = Arrays.asList(TagTypeEnum.PRE_SOLD.name(), TagTypeEnum.SOLD.name());
    //未结清分期状态
    public static final List<String> PLAN_UNPAID_STATUS = Lists.newArrayList(TermStatus.U.name(), TermStatus.X.name(), TermStatus.O.name());
    //预约处理中状态
    public static final List<String> RESERVE_STATUS = Lists.newArrayList(ReserveStatus.INIT.name(), ReserveStatus.SYNC.name(), ReserveStatus.MATCH.name());

    @Autowired
    private OfflineRepayReserveInfoMapper repayReserveInfoMapper;
    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Autowired
    private OfflineRepayReserveDetailService offlineRepayReserveDetailService;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private OfflineRepayReserveMigrateService reserveMigrateService;
    @Autowired
    private Configs configs;
    @Autowired
    private OfflineReserveRepayHandleService offlineReserveRepayHandleService;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private CheckCommonService checkCommonService;
    @Autowired
    private OfflineReserveRepayClient offlineReserveRepayClient;

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    /**
     * 预约保存调用
     *
     * @param req
     * @param invokeFlag
     * @return
     */
    public OfflineReserveRepayResp invokeSave(OfflineReserveRepayReq req, String invokeFlag) {
        OfflineReserveRepayResp resp;
        Boolean grayFlag = null;
        //系统内部调用
        if (Constants.INNER_INVOKE.equals(invokeFlag)) {
            resp = innerGraySave(req);
        } else {
            //模拟外部调用
            grayFlag = reserveMigrateService.doubleGrayFlag(req.getUid());
            if (grayFlag) {
                resp = outterGraySave(req);
            } else {
                //原逻辑调loancore
                resp = covertLoan2AoSave(req);
            }
        }
        log.info("reserve-invokeSave->invokeFlag:{},doubleGrayFlag:{},uid:{},reserveNo:{}", invokeFlag, grayFlag, req.getUid(), req.getReserveNo());
        return resp;
    }

    /**
     * 双写阶段
     * loancore全量,AO全量(调用方控制灰度,AO提供新接口进来的请求都是灰度内)
     * 单写阶段
     * loancore灰度外单写,AO全量
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayResp outterGraySave(OfflineReserveRepayReq req) {
//        OfflineReserveRepayResp resp = new OfflineReserveRepayResp();
        return saveOfflineReserveRepay(req, null);
//        //无配置,双写,单写灰度外写loancore
//        if (reserveMigrateService.loanGray(req.getUid())) {
//            resp = covertLoan2AoSave(req);
//        }
//        //双写灰度(外部调用即为双写灰度,不用判断),单写灰度全量写,不用判断
//        if (reserveMigrateService.aoGray(req.getUid())) {
//            if (reserveMigrateService.loanGray(req.getUid())) {
//                //loancore成功才会落AO
//                if (RespCode.isSuccess(resp.getRespCode())) {
//                    if (StringUtils.isNotEmpty(req.getReserveNo())) {
//                        // 更新操作
//                        return saveOfflineReserveRepay(req, null);
//                    }
//                    // 保存操作用loancore返回的reserveNo
//                    req.setReserveNo(resp.getReserveNo());
//                    return saveOfflineReserveRepay(req, Constants.SYNC_INVOKE);
//                }
//            } else {
//                //走此
//                return saveOfflineReserveRepay(req, null);
//            }
//        }
//        return resp;
    }

    /**
     * 双读阶段
     * loancore全量
     * 单读阶段
     * loancore查灰度外,AO查灰度内
     *
     * @param req
     * @return
        */
    public OfflineReserveRepayQueryResp grayQuery(OfflineReserveRepayQueryReq req) {
        OfflineReserveRepayQueryResp result = new OfflineReserveRepayQueryResp();
        result.setDetails(new ArrayList<>());
        result.setRespCode(RespCode.S_000.name());
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        if (StringUtils.isNotEmpty(req.getUid())) {
            log.info("reserve-grayQuery->uid:{},reserveNo:{}", req.getUid(), req.getReserveNo());
            //无配置,双写,单写灰度外读loancore
            if (reserveMigrateService.loanGray(req.getUid())) {
                return covertLoan2AoQuery(req);
            }
            if (reserveMigrateService.aoGray(req.getUid())) {
                return queryOfflineRepayReserveInfo(req);
            }
        } else {
            log.info("reserve-grayQuery->req:{}", JSON.toJSONString(req));
            //双写调loancore,单写调AO
//            if (ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel()) || migrateConfig.getMigratelevel() == null) {
//                List<String> loanReserveNos = new ArrayList<>();
//                OfflineReserveRepayQueryResp loanResp = covertLoan2AoQuery(req);
//                if (CollectionUtils.isNotEmpty(loanResp.getDetails())) {
//                    loanReserveNos = loanResp.getDetails().stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).distinct().collect(Collectors.toList());
//                    result.setDetails(loanResp.getDetails());
//                }
//                log.info("reserve-grayQuery->loancore:reserveNos:{}", JSON.toJSONString(loanReserveNos));
//                //查询结果对账
//                OfflineReserveRepayQueryResp aoResp = queryOfflineRepayReserveInfo(req);
//                reconReserveDeatil(req, loanResp, aoResp);
//            } else {
                List<String> aoReserveNos = new ArrayList<>();
                OfflineReserveRepayQueryResp aoResp = queryOfflineRepayReserveInfo(req);
                if (CollectionUtils.isNotEmpty(aoResp.getDetails())) {
                    aoReserveNos = aoResp.getDetails().stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).distinct().collect(Collectors.toList());
                    result.setDetails(aoResp.getDetails());
                }
                log.info("reserve-grayQuery->ao:reserveNos:{}", JSON.toJSONString(aoReserveNos));
//            }
        }
        return result;
    }

    /**
     * 分页查询接口
     * 有灰度走灰度,没灰度走单写
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayPageQueryResp grayPageQuery(OfflineReserveRepayPageQueryReq req) {
        OfflineReserveRepayPageQueryResp result = new OfflineReserveRepayPageQueryResp();
        result.setRespCode(RespCode.S_000.name());
        result.setDetails(new ArrayList<>());
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        if (StringUtils.isNotEmpty(req.getUid())) {
            log.info("reserve-grayPageQuery->uid:{},reserveNo:{}", req.getUid(), req.getReserveNo());
            //无配置,双写,单写灰度外读loancore
            if (reserveMigrateService.loanGray(req.getUid())) {
                return covertLoan2AoPageQuery(req);
            }
            if (reserveMigrateService.aoGray(req.getUid())) {
                return queryPageOfflineRepayReserveInfo(req);
            }
        } else {
            log.info("reserve-grayPageQuery->req:{}", JSON.toJSONString(req));
            //双写调loancore,单写调AO
            if (ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel()) || migrateConfig.getMigratelevel() == null) {
                OfflineReserveRepayPageQueryResp loanResp = covertLoan2AoPageQuery(req);
                List<String> loanReserveNos = loanResp.getDetails().stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).distinct().collect(Collectors.toList());
                result.setDetails(loanResp.getDetails());
                result.setPageNo(loanResp.getPageNo());
                result.setTotalRecord(loanResp.getTotalRecord());
                result.setTotalPageNum(loanResp.getTotalPageNum());
                log.info("reserve-grayQuery->loancore:reserveNos:{}", JSON.toJSONString(loanReserveNos));
            } else {
                OfflineReserveRepayPageQueryResp aoResp = queryPageOfflineRepayReserveInfo(req);
                List<String> aoReserveNos = aoResp.getDetails().stream().map(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo).distinct().collect(Collectors.toList());
                result.setDetails(aoResp.getDetails());
                result.setPageNo(aoResp.getPageNo());
                result.setTotalRecord(aoResp.getTotalRecord());
                result.setTotalPageNum(aoResp.getTotalPageNum());
                log.info("reserve-grayQuery->ao:reserveNos:{}", JSON.toJSONString(aoReserveNos));
            }
        }
        return result;
    }

    /**
     * 内部方法调用 更新灰度方法
     * 双写阶段：全量写loancore,灰度内写AO
     * 单写阶段：全量写AO,灰度外写loancore
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayResp innerGraySave(OfflineReserveRepayReq req) {
        OfflineReserveRepayResp resp = new OfflineReserveRepayResp();
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        log.info("reserve-innerGraySave->uid:{},reserveNo:{}", req.getUid(), req.getReserveNo());
        if (!ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel())) {
            resp = saveOfflineReserveRepay(req, null);
        }
        //已全量，以下逻辑可删除
//        if (reserveMigrateService.loanGray(req.getUid())) {
//            resp = covertLoan2AoSave(req);
//            try {
//                //双写灰度内同步更新(TODO notice:内部灰度必须在外部调用方灰度前完成,不然AO数据状态同步灰度外的会丢失)
//                if (ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel())) {
//                    ReserveFlowMigrateConfigBo config = configs.getReserveFlowGrayConfig();
//                    if (ReserveMigrateGrayEnum.GRAY.equals(config.getAoFlag()) && reserveMigrateService.uidGrayFlag(req.getUid(), config.getGrayUidPrefixList())) {
//                        saveOfflineReserveRepay(req, null);
//                    }
//                }
//            } catch (Exception e) {
//                log.error("双写灰度内更新失败,req:{}" + JSON.toJSONString(req), e);
//            }
//        }
        return resp;
    }

    /**
     * 内部方法调用 更新灰度方法
     *
     * @param req
     * @param uid
     */
    public OfflineReserveDetailResp innerGrayUpdate(OfflineReserveDetailReq req, String uid) {
        OfflineReserveDetailResp resp = null;
        log.info("reserve-innerGraySave->uid:{},reserveNo:{}", req.getUid(), req.getReserveNo());
        ReserveFlowMigrateConfigBo migrateConfig = configs.getReserveFlowMigrateConfig();
        if (!ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel())) {
            resp = updateReserveDetail(req);
        }

        if (reserveMigrateService.loanGray(uid)) {
            cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq loanReq = BeanCopyUtil.depthCopy(req, cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq.class);
            cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailResp loanResp = offlineReserveRepayClient.updateReserveDetail(loanReq);

            try {
                //双写灰度内同步更新(TODO notice:内部灰度必须在外部调用方灰度前完成,不然AO数据状态同步灰度外的会丢失)
                if (ReserveMigrateLevelEnum.DOUBLE.equals(migrateConfig.getMigratelevel())) {
                    ReserveFlowMigrateConfigBo config = configs.getReserveFlowGrayConfig();
                    if (ReserveMigrateGrayEnum.GRAY.equals(config.getAoFlag()) && reserveMigrateService.uidGrayFlag(uid, config.getGrayUidPrefixList())) {
                        updateReserveDetail(req);
                    }
                }
            } catch (Exception e) {
                log.error("双写灰度内更新失败,req:{}" + JSON.toJSONString(req), e);
            }
            return BeanCopyUtil.depthCopy(loanResp, OfflineReserveDetailResp.class);
        }
        return resp;
    }

    private OfflineReserveRepayResp covertLoan2AoSave(OfflineReserveRepayReq req) {
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq loanReq = BeanCopyUtil.depthCopy(req, cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq.class);
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayResp loanResp = offlineReserveRepayClient.offlineReserveRepay(loanReq);
        return BeanCopyUtil.depthCopy(loanResp, OfflineReserveRepayResp.class);
    }

    private OfflineReserveRepayQueryResp covertLoan2AoQuery(OfflineReserveRepayQueryReq req) {
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryReq loanReq = new cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryReq();
        BeanUtils.copyProperties(req, loanReq);
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp loanResp = offlineReserveRepayClient.queryOfflineRepayReserveInfo(loanReq);
        return BeanCopyUtil.depthCopy(loanResp, OfflineReserveRepayQueryResp.class);
    }

    private OfflineReserveRepayPageQueryResp covertLoan2AoPageQuery(OfflineReserveRepayPageQueryReq req) {
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayPageQueryReq loanReq = new cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayPageQueryReq();
        BeanUtils.copyProperties(req, loanReq);
        cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayPageQueryResp loanResp = offlineReserveRepayClient.queryPageOfflineRepayReserveInfo(loanReq);
        return BeanCopyUtil.depthCopy(loanResp, OfflineReserveRepayPageQueryResp.class);
    }

    /**
     * 预约明细对账
     */
    private void reconReserveDeatil(OfflineReserveRepayQueryReq req, OfflineReserveRepayQueryResp loanResp, OfflineReserveRepayQueryResp aoResp) {
        try {
            int loanCount = CollectionUtils.isNotEmpty(loanResp.getDetails()) ? loanResp.getDetails().size() : 0;
            int aoCount = CollectionUtils.isNotEmpty(aoResp.getDetails()) ? aoResp.getDetails().size() : 0;
            //1.预约条数校验
            if (loanCount != aoCount) {
                log.warn("预约记录条数不一致,loan:{},ao:{},req:{}", loanCount, aoCount, JSON.toJSONString(req));
                return;
            }

            ReserveFlowMigrateConfigBo config = configs.getReserveFlowGrayConfig();
            Map<String, OfflineReserveRepayQueryResp.ReserveRepayDetail> apDetailMap = aoResp.getDetails().stream().collect(Collectors.toMap(OfflineReserveRepayQueryResp.ReserveRepayDetail::getReserveNo, Function.identity()));
            for (OfflineReserveRepayQueryResp.ReserveRepayDetail loanDetail : loanResp.getDetails()) {
                String reseveNo = loanDetail.getReserveNo();
                String uid = loanDetail.getOfflineRepayReserveInfoItem().getUid();
                //2.预约记录缺失校验
                OfflineReserveRepayQueryResp.ReserveRepayDetail aoDetail = apDetailMap.get(reseveNo);
                if (aoDetail == null) {
                    if (ReserveMigrateGrayEnum.GRAY.equals(config.getAoFlag()) && !reserveMigrateService.uidGrayFlag(uid, config.getGrayUidPrefixList())) {
                        //灰度内为空正常
                        continue;
                    }
                    log.warn("AO预约记录缺失,reserveNo:{}", reseveNo);
                    continue;
                }
                //预约记录校验
                reconReserveInfo(reseveNo, loanDetail.getOfflineRepayReserveInfoItem(), aoDetail.getOfflineRepayReserveInfoItem());
                //预约明细校验
                reconReserveDetails(reseveNo, loanDetail.getOfflineRepayReserveDetailItems(), aoDetail.getOfflineRepayReserveDetailItems());
            }
        } catch (Exception e) {
            log.warn("预约记录对账异常:loanResp:{},aoResp:{}", JSON.toJSONString(loanResp), JSON.toJSONString(aoResp));
        }
    }

    /**
     * 预约信息对账
     *
     * @param reserveNo
     * @param loanItem
     * @param aoItem
     */
    private boolean reconReserveInfo(String reserveNo, Object loanItem, Object aoItem) {
        boolean isEqual = CompareUtil.compareObject(loanItem, aoItem, reserveNo);
        String loanStr = JSON.toJSONString(loanItem);
        String aoStr = JSON.toJSONString(aoItem);
        if (!isEqual) {
            log.warn("预约记录对账差异,reserveNo:{},loanItem:{},aoItem:{}", reserveNo, loanStr, aoStr);
            return false;
        }
        return true;
    }

    /**
     * 预约明细对账
     *
     * @param reserveNo
     * @param loanDetails
     * @param aoDetails
     */
    private boolean reconReserveDetails(String reserveNo, List<OfflineRepayReserveDetailItem> loanDetails, List<OfflineRepayReserveDetailItem> aoDetails) {
        if (loanDetails.size() != aoDetails.size()) {
            log.warn("预约明细对账差异,reserveNo:{},loanDetails:{},aoDetails:{}", reserveNo, JSON.toJSONString(loanDetails), JSON.toJSONString(aoDetails));
            return false;
        }
        Map<String, OfflineRepayReserveDetailItem> aoPlanMap = aoDetails.stream().collect(Collectors.toMap(OfflineRepayReserveDetailItem::getStagePlanNo, Function.identity()));
        for (OfflineRepayReserveDetailItem loanDetail : loanDetails) {
            String stagePlanNo = loanDetail.getStagePlanNo();
            OfflineRepayReserveDetailItem aoDetail = aoPlanMap.get(stagePlanNo);
            if (aoDetail == null) {
                log.warn("预约明细对账差异[分期不存在],reserveNo:{},stagePlanNo:{},loanDetails:{},aoDetails:{}", reserveNo, stagePlanNo, JSON.toJSONString(loanDetails), JSON.toJSONString(aoDetails));
                return false;
            }
            boolean reserveInfoMatch = reconReserveInfo(reserveNo, loanDetail, aoDetail);
            if (!reserveInfoMatch)
                return false;
        }
        return true;
    }

    /**
     * 预约保存
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayResp saveOfflineReserveRepay(OfflineReserveRepayReq req, String syncFlag) {
        OfflineReserveRepayResp resp = new OfflineReserveRepayResp();
        resp.setRespCode(RespCode.S_000.name());
        try {
            if (StringUtils.isEmpty(req.getReserveNo()) || Constants.SYNC_INVOKE.equals(syncFlag)) {
                // 兼容还享花预约还款
                dealBillReserveRepay(req);
                //参数校验
                checkParam(req);
                //新增预约 同步标识,双写时需要和核心预约单号保持一致
                String reserveNo = Constants.SYNC_INVOKE.equals(syncFlag) ? req.getReserveNo() : workOrderNoProduceUtil.geneReserveNo();
                OfflineRepayReserveInfo reserveInfo = covertReserveInfo(req, reserveNo);
                List<OfflineRepayReserveDetail> reserveDetails = buildReserveDetail(req.getUid(), reserveNo, req.getReserveTerms());
                saveReverseInfo(reserveInfo, reserveDetails);
                //单写,保存工单信息
                saveReverseProcess(reserveInfo, reserveDetails);
                resp.setReserveNo(reserveNo);
            } else {
                if (StringUtils.isNotBlank(req.getReserveStatus()) && ReserveStatus.valueFrom(req.getReserveStatus()) == null) {
                    RespCode.E_001.exception("预约线下还款调账状态不正确");
                }
                // 更新预约
                OfflineRepayReserveInfo offlineRepayReserveInfo = offlineWorkOrderNoExists(req.getReserveNo());
                if (offlineRepayReserveInfo == null) {
                    RespCode.E_001.exception("预约信息不存在");
                }
                if (StringUtils.isNotBlank(req.getCurrentReserveStatus()) && !offlineRepayReserveInfo.getReserveStatus().equals(req.getCurrentReserveStatus())) {
                    RespCode.E_001.exception("预约信息状态不正确");
                }
                //更新预约还款信息
                updateReverseInfo(offlineRepayReserveInfo, req);
                resp.setReserveNo(req.getReserveNo());
            }
        } catch (ProcessException e) {
            log.warn("OfflineReserveRepay save ProcessException", e);
            resp.setRespCode(e.getErrorCode());
            resp.setRespDesc(e.getMessage());
        }
        return resp;
    }

    /**
     * 生成工单信息
     *
     * @param offlineRepayReserveInfo
     * @param reserveDetails
     */
    private void saveReverseProcess(OfflineRepayReserveInfo offlineRepayReserveInfo, List<OfflineRepayReserveDetail> reserveDetails) {
        String uid = offlineRepayReserveInfo.getUid();
        String reserveNo = offlineRepayReserveInfo.getReserveNo();
        log.info("save process start reserveNo = {}", reserveNo);
        if (reserveMigrateService.innerGray(uid)) {
            // 重新试算，并更新核心金额
            Integer reapyAmount = reserveDetailRepayAmount(offlineRepayReserveInfo, reserveDetails);
            OfflineRepayReserveInfo updateReserveInfo = new OfflineRepayReserveInfo();
            updateReserveInfo.setRepayAmount(reapyAmount);
            updateReserveInfo.setReserveStatus(ReserveStatus.SYNC.name());
            OfflineRepayReserveInfoExample example = new OfflineRepayReserveInfoExample();
            example.createCriteria().andReserveNoEqualTo(reserveNo).andReserveStatusEqualTo(ReserveStatus.INIT.name());
            int count = updateByExampleSelective(updateReserveInfo, example);
            if (count > 0) {
                //生成工单信息
                Org department = innerssoVoFeignClientProxy.getUserOrg(offlineRepayReserveInfo.getCreatedId());
                OfflineRepayReserveProcess record = buildOfflineRepayReserveProcess(offlineRepayReserveInfo, department, offlineReserveRepayHandleService.getReserveCustStatus(uid));
                offlineRepayReserveProcessMapper.insertSelective(record);
                //预约成功通知
                offlineReserveRepayHandleService.sendReserveSucMsg(uid, reserveNo, department, offlineRepayReserveInfo.getReserveChannel(), offlineRepayReserveInfo.getSubmitAmount());
            }
        }
    }

    /**
     * API渠道,需要试算重新获取还款金额
     */
    private Integer reserveDetailRepayAmount(OfflineRepayReserveInfo reserveInfo, List<OfflineRepayReserveDetail> reserveDetails) {
        String uid = reserveInfo.getUid();
        String reserveNo = reserveInfo.getReserveNo();
        // 如果是APP渠道，重新试算，并将试算后的明细金额推送核心更新
        if (Constants.APP_CHANNEL.equals(reserveInfo.getReserveChannel())) {
            try {
                // 处理APP渠道by账单
                if (TradeTypeEnum.STMT.name().equals(reserveInfo.getTradeType())) {
                    return handleAppChannelByStmt(reserveDetails, uid);
                } else {
                    // 处理APP渠道by订单
                    return handleAppChannelByOrder(reserveInfo, reserveDetails, uid);
                }
            } catch (Exception e) {
                log.error("处理APP渠道的单子 = {}, ", reserveNo, e);
                if (e instanceof CjjClientException) {
                    String errorMsg = "所提交分期的状态发生变化";
                    reserveInfo.setReserveStatus(ReserveStatus.FAIL.name());
                    reserveInfo.setErrorMsg(errorMsg);
                    updateByPrimaryKeySelective(reserveInfo);
                }
            }
        }
        return null;
    }

    /**
     * 处理APP渠道by账单
     *
     * @param reserveDetails
     * @param uid
     */
    private int handleAppChannelByStmt(List<OfflineRepayReserveDetail> reserveDetails, String uid) {
        log.info("处理APP渠道by账单");
        // 获取账单号
        List<String> stmtNoCollect = reserveDetails.stream()
                .map(OfflineRepayReserveDetail::getStmtNo)
                .distinct()
                .collect(Collectors.toList());
        // 根据账单号重新试算
        List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoCollect,null, null);
        // 更新核心分期明细金额-账单制
        Checker.checkAndThrowException(reserveDetails.size() != enjoyTrailBOS.size(), "分期明细数量错误");
        return enjoyTrailBOS.stream().mapToInt(EnjoyTrailBO::getRepayAmount).sum();
    }

    /**
     * 处理APP渠道by订单
     *
     * @param reserveInfo
     * @param reserveDetails
     * @param uid
     */
    private int handleAppChannelByOrder(OfflineRepayReserveInfo reserveInfo, List<OfflineRepayReserveDetail> reserveDetails, String uid) {
        log.info("处理APP渠道by订单");
        List<String> orderNoList = reserveDetails.stream().map(OfflineRepayReserveDetail::getBillNo).distinct().collect(Collectors.toList());
        List<String> planNoCollect = reserveDetails.stream().map(OfflineRepayReserveDetail::getTermId).distinct().collect(Collectors.toList());
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);

        //校验app渠道单子：需要资方试算的订单只允许还逾期或者提前结清
        reserveCommonService.checkBankTrial(respFeign, planNoCollect);
        // 重新试算还款金额
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult = getTrialResult(uid, reserveDetails);
        // 更新核心分期明细金额-订单制
        Checker.checkAndThrowException(reserveDetails.size() != trialResult.size(), "分期明细数量错误");
        int repayAmount = 0;
        List<OfflineReserveDetailReq.ReserveDetail> reserveDetailsNew = new ArrayList<>();
        for (OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo : trialResult) {
            // 统计预约单实还金额
            repayAmount += IntegerUtil.nullToZeroInt(trialResultPlanInfo.getRepayAmount());
            OfflineReserveDetailReq.ReserveDetail reserveDetail = new OfflineReserveDetailReq.ReserveDetail();
            reserveDetail.setStagePlanNo(trialResultPlanInfo.getPlanNo());
            reserveDetail.setRepayAmount(trialResultPlanInfo.getRepayAmount());
            reserveDetailsNew.add(reserveDetail);
        }

        OfflineReserveDetailReq offlineReserveDetailReq = new OfflineReserveDetailReq();
        offlineReserveDetailReq.setReserveNo(reserveInfo.getReserveNo());
        offlineReserveDetailReq.setReserveDetails(reserveDetailsNew);
        offlineReserveDetailReq.setRepayAmount(repayAmount);
        log.info("更新核心分期明细金额 = {}", JSON.toJSONString(offlineReserveDetailReq));
        offlineReserveRepayClientProxy.updateReserveDetailRepayAmount(offlineReserveDetailReq, uid);
        // 统计预约单实还金额
        return repayAmount;
    }

    /**
     * 重新试算还款金额
     *
     * @return
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResult(String uid, List<OfflineRepayReserveDetail> reserveDetails) {
        List<OfflineRepayReserveTrialReq.TrialPlanInfo> trialPlanInfoList = new ArrayList<>();
        // 组装参数
        reserveDetails.forEach(offlineRepayReserveDetailItem -> {
            OfflineRepayReserveTrialReq.TrialPlanInfo planInfo = new OfflineRepayReserveTrialReq.TrialPlanInfo();
            planInfo.setOrderNo(offlineRepayReserveDetailItem.getBillNo());
            planInfo.setPlanNo(offlineRepayReserveDetailItem.getTermId());
            planInfo.setLeftAmount(offlineRepayReserveDetailItem.getAmount());
            trialPlanInfoList.add(planInfo);
        });

        List<String> orderNoList = reserveDetails.stream().map(OfflineRepayReserveDetail::getBillNo).collect(Collectors.toList());
        List<String> planNoList = reserveDetails.stream().map(OfflineRepayReserveDetail::getTermId).collect(Collectors.toList());

        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        // 校验
        reserveCommonService.splitCommonCheck(trialPlanInfoList, loanList);
        // 重新试算
        return checkCommonService.getTrialResult(uid, respFeign, planNoList, null);
    }

    public OfflineRepayReserveProcess buildOfflineRepayReserveProcess(OfflineRepayReserveInfo offlineRepayReserveInfo,
                                                                      Org department, OfflineProcessExt extend) {
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setUid(offlineRepayReserveInfo.getUid());
        record.setReserveNo(offlineRepayReserveInfo.getReserveNo());
        record.setReserveStatus(ReserveStatusEnum.SYNC.name());
        record.setRemark(offlineRepayReserveInfo.getRemark());
        record.setParRepaymentFlag(offlineRepayReserveInfo.getParRepaymentFlag());
        record.setSuperiorReserveNo(offlineRepayReserveInfo.getSuperiorReserveNo());
        record.setCreatedId(offlineRepayReserveInfo.getCreatedId());
        record.setCreatedBy("SYSTEM");
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        record.setUpdatedBy("SYSTEM");
        record.setPathLabel(department != null ? department.getPathLabel() : null);
        record.setExtend(JSONObject.toJSONString(extend));
        return record;
    }

    /**
     * 更新预约明细
     *
     * @param req
     * @return
     */
    public OfflineReserveDetailResp updateReserveDetail(OfflineReserveDetailReq req) {
        OfflineReserveDetailResp resp = new OfflineReserveDetailResp();
        try {
            OfflineRepayReserveInfo offlineRepayReserveInfo = offlineWorkOrderNoExists(req.getReserveNo());
            if (offlineRepayReserveInfo == null) {
                RespCode.E_001.exception("预约信息不存在");
            }
            if (!ReserveStatusEnum.reservingStatus().contains(offlineRepayReserveInfo.getReserveStatus())) {
                RespCode.E_001.exception("预约状态错误");
            }

            List<OfflineReserveDetailReq.ReserveDetail> reserveDetails = req.getReserveDetails();
            List<String> reserveTermIds = reserveDetails.stream()
                    .map(OfflineReserveDetailReq.ReserveDetail::getStagePlanNo)
                    .collect(Collectors.toList());
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineRepayReserveDetailService.queryReserveDetailsByPlanNo(reserveTermIds);
            if (CollectionUtils.isEmpty(repayReserveDetails)) {
                RespCode.E_011.exception("预约分期数据不正确");
            }
            boolean match = repayReserveDetails.stream().anyMatch(no -> no.getReserveNo().equals(req.getReserveNo()));
            if (!match) {
                RespCode.E_011.exception("预约分期和预约单号不匹配");
            }

            // 更新预约信息
            updateReserseInfo(offlineRepayReserveInfo, req.getRepayAmount());
            // 更新预约明细
            updateReserveDetail(offlineRepayReserveInfo, req);
            resp.setRespCode(RespCode.S_000.name());
        } catch (ProcessException e) {
            log.warn("OfflineReserveRepay update occur ProcessException", e);
            resp.setRespCode(e.getErrorCode());
            resp.setRespDesc(e.getMessage());
        }
        return resp;
    }

    /**
     * 查询线下预约还款信息
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(OfflineReserveRepayQueryReq req) {
        OfflineReserveRepayQueryResp resp = new OfflineReserveRepayQueryResp();
        if (StringUtils.isAllBlank(req.getUid(), req.getMobile(), req.getName(), req.getReserveChannel(), req.getOperator(), req.getReserveNo())
                && req.getReserveStartDate() == null && req.getReserveEndDate() == null && req.getReserveStatus() == null) {
            RespCode.E_001.exception("线下还款预约信息查询参数不能为空");
        }
        List<OfflineRepayReserveInfo> offlineRepayReserveInfos = queryReserveInfosByExample(req);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> repayDetails = convertRepayDetails(offlineRepayReserveInfos);
        resp.setDetails(repayDetails);
        return resp;
    }

    /**
     * 分页查询线下预约还款信息
     *
     * @param req
     * @return
     */
    public OfflineReserveRepayPageQueryResp queryPageOfflineRepayReserveInfo(OfflineReserveRepayPageQueryReq req) {
        OfflineReserveRepayPageQueryResp resp = new OfflineReserveRepayPageQueryResp();
        if (req.getPageNo() == null) {
            req.setPageNo(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(100);
        }

        String billNo = req.getBillNo();
        List<String> reserveNos = null;
        if (StringUtils.isNotBlank(billNo)) {
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineRepayReserveDetailService.queryReserveDetailsByOrderNo(billNo);
            if (CollectionUtils.isEmpty(repayReserveDetails)) {
                resp.setDetails(new ArrayList<>());
                resp.setPageNo(req.getPageNo());
                resp.setTotalRecord(0);
                resp.setTotalPageNum(0);
                resp.setRespDesc(String.format("billNo %s not find reserve", billNo));
                return resp;
            }
            reserveNos = repayReserveDetails.stream().map(OfflineRepayReserveDetail::getReserveNo).collect(Collectors.toList());

        }
        PageHelper.startPage(req.getPageNo(), req.getPageSize());
        OfflineRepayReserveInfoExample example = getExample(req, reserveNos);
        List<OfflineRepayReserveInfo> offlineRepayReserveInfos = queryOfflineRepayReserveInfos(example);
        long count = countByExample(example);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> repayDetails = convertRepayDetails(offlineRepayReserveInfos);
        resp.setDetails(repayDetails);
        resp.setPageNo(req.getPageNo());
        int totalRecord = Math.toIntExact(count);
        resp.setTotalRecord(totalRecord);
        resp.setTotalPageNum(calculatePageCount(totalRecord, req.getPageSize()));
        return resp;
    }

    private OfflineRepayReserveInfoExample getExample(OfflineReserveRepayPageQueryReq req, List<String> reserveNos) {
        OfflineRepayReserveInfoExample example = new OfflineRepayReserveInfoExample();
        OfflineRepayReserveInfoExample.Criteria criteria = example.createCriteria();
        if (CollectionUtils.isNotEmpty(reserveNos))
            criteria.andReserveNoIn(reserveNos);
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
        if (StringUtils.isNotBlank(req.getName())) {
            criteria.andNameLike(req.getName());
        }
        if (StringUtils.isNotBlank(req.getMobile())) {
            criteria.andMobileEqualTo(req.getMobile());
        }
        if (StringUtils.isNotBlank(req.getReserveNo())) {
            criteria.andReserveNoEqualTo(req.getReserveNo());
        }
        if (StringUtils.isNotBlank(req.getReserveChannel())) {
            criteria.andReserveChannelEqualTo(req.getReserveChannel());
        }
        if (StringUtils.isNotBlank(req.getOperator())) {
            criteria.andOperatorLike(req.getOperator());
        }
        if (StringUtils.isNotBlank(req.getExtraOperator())) {
            criteria.andExtraOperatorLike(req.getExtraOperator());
        }
        if (req.getReserveStartDate() != null) {
            criteria.andReserveDateGreaterThanOrEqualTo(req.getReserveStartDate());
        }
        if (req.getReserveEndDate() != null) {
            criteria.andReserveDateLessThanOrEqualTo(req.getReserveEndDate());
        }
        if (CollectionUtils.isNotEmpty(req.getReserveStatus())) {
            criteria.andReserveStatusIn(req.getReserveStatus());
        }
        if (StringUtils.isNotBlank(req.getReserveState())) {
            criteria.andReserveStatusEqualTo(req.getReserveState());
        }
        example.setOrderByClause("reserve_date desc");
        return example;
    }

    private Integer calculatePageCount(int totalRecord, int pageSize) {
        return (totalRecord + pageSize - 1) / pageSize;
    }

    /**
     * 保存预约信息
     *
     * @param reserveInfo
     * @param offlineRepayReserveDetails
     */
    @Transactional(transactionManager = "transactionManager0")
    public void saveReverseInfo(OfflineRepayReserveInfo reserveInfo, List<OfflineRepayReserveDetail> offlineRepayReserveDetails) {
        if (reserveInfo != null) {
            insert(reserveInfo);
            if (CollectionUtils.isNotEmpty(offlineRepayReserveDetails)) {
                offlineRepayReserveDetails.forEach(offlineRepayReserveDetail -> offlineRepayReserveDetailService.insert(offlineRepayReserveDetail));
            }
        }
    }

    /**
     * 构建预约信息
     *
     * @param req
     * @return
     */
    private OfflineRepayReserveInfo covertReserveInfo(OfflineReserveRepayReq req, String reserveNo) {
        OfflineRepayReserveInfo offlineRepayReserveInfo = new OfflineRepayReserveInfo();
        offlineRepayReserveInfo.setUid(req.getUid());
        offlineRepayReserveInfo.setName(req.getName());
        offlineRepayReserveInfo.setMobile(req.getMobile());
        offlineRepayReserveInfo.setReserveNo(reserveNo);
        offlineRepayReserveInfo.setReserveChannel(req.getReserveChannel());
        offlineRepayReserveInfo.setReserveDate(req.getReserveDate());
        offlineRepayReserveInfo.setReserveStatus(req.getReserveStatus());
        offlineRepayReserveInfo.setAmount(req.getAmount());
        offlineRepayReserveInfo.setRepayAmount(req.getRepayAmount());
        offlineRepayReserveInfo.setIsAccountAdjust(req.getIsAccountAdjust());
        offlineRepayReserveInfo.setAccountAdjustType(req.getAccountAdjustType());
        offlineRepayReserveInfo.setAccountAdjustAmount(req.getAccountAdjustAmount());
        offlineRepayReserveInfo.setAccountAdjustReason(req.getAccountAdjustReason());
        offlineRepayReserveInfo.setAdjustGroup(req.getAdjustGroup());
        offlineRepayReserveInfo.setRemark(req.getRemark());
        offlineRepayReserveInfo.setExtend(req.getExtend());
        offlineRepayReserveInfo.setCreatedId(req.getCreatedId());
        offlineRepayReserveInfo.setOperator(req.getOperator());
        offlineRepayReserveInfo.setExtraOperator(req.getExtraOperator());
        offlineRepayReserveInfo.setErrorCode(req.getErrorCode());
        offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
        offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
        offlineRepayReserveInfo.setParRepaymentFlag(req.getParRepaymentFlag());
        offlineRepayReserveInfo.setSuperiorReserveNo(req.getSuperiorReserveNo());
        offlineRepayReserveInfo.setSubmitAmount(req.getSubmitAmount());
        offlineRepayReserveInfo.setTradeType(req.getTradeType());
        offlineRepayReserveInfo.setCreatedBy(Constants.SYS_AUTO);
        offlineRepayReserveInfo.setUpdatedBy(Constants.SYS_AUTO);

        return offlineRepayReserveInfo;
    }

    /**
     * 构建预约明细信息
     *
     * @param uid
     * @param reserveNo
     * @param reserveTerms
     * @return
     */
    private List<OfflineRepayReserveDetail> buildReserveDetail(String uid, String reserveNo, List<OfflineReserveRepayReq.ReserveTerm> reserveTerms) {
        List<OfflineRepayReserveDetail> repayReserveDetails = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(reserveTerms)) {
            reserveTerms.forEach(reserveTerm -> {
                OfflineRepayReserveDetail offlineRepayReserveDetail = new OfflineRepayReserveDetail();
                offlineRepayReserveDetail.setUid(uid);
                offlineRepayReserveDetail.setReserveNo(reserveNo);
                offlineRepayReserveDetail.setBillNo(reserveTerm.getOrderNo());
                offlineRepayReserveDetail.setTermId(reserveTerm.getStagePlanNo());
                offlineRepayReserveDetail.setTermNo(reserveTerm.getStageNo());
                offlineRepayReserveDetail.setAmount(reserveTerm.getAmount());
                offlineRepayReserveDetail.setRepayAmount(reserveTerm.getRepayAmount());
                offlineRepayReserveDetail.setRepayDate(reserveTerm.getRepayDate());
                offlineRepayReserveDetail.setExtend(reserveTerm.getExtend());
                offlineRepayReserveDetail.setStmtNo(reserveTerm.getStmtNo());
                offlineRepayReserveDetail.setCreatedBy(Constants.SYS_AUTO);
                offlineRepayReserveDetail.setUpdatedBy(Constants.SYS_AUTO);
                repayReserveDetails.add(offlineRepayReserveDetail);
            });
        }
        return repayReserveDetails;
    }

    /**
     * 保存校验
     *
     * @param req
     */
    private void checkParam(OfflineReserveRepayReq req) {
        if (StringUtils.isAnyBlank(req.getUid(), req.getReserveChannel())
                || req.getReserveDate() == null
                || ObjectUtils.defaultIfNull(req.getAmount(), 0) <= 0
                || ObjectUtils.defaultIfNull(req.getRepayAmount(), 0) < 0
                || CollectionUtils.isEmpty(req.getReserveTerms())) {
            RespCode.E_001.exception("预约线下还款信息不正确");

        }
        if (StringUtils.isBlank(req.getReserveStatus())) {
            RespCode.E_001.exception("预约线下还款调账状态不能为空");

        }
        if (ReserveStatusEnum.valueFrom(req.getReserveStatus()) == null) {
            RespCode.E_001.exception("预约线下还款预约状态不正确");

        }

        List<OfflineReserveRepayReq.ReserveTerm> reserveTerms = req.getReserveTerms();
        for (OfflineReserveRepayReq.ReserveTerm reserveTerm : reserveTerms) {
            if (StringUtils.isAnyBlank(reserveTerm.getOrderNo(), reserveTerm.getStagePlanNo())
                    || reserveTerm.getStageNo() == null
                    || reserveTerm.getRepayDate() == null
                    || ObjectUtils.defaultIfNull(reserveTerm.getAmount(), 0) <= 0
                    || ObjectUtils.defaultIfNull(reserveTerm.getRepayAmount(), 0) < 0) {
                RespCode.E_001.exception("预约线下还款明细信息不正确");

            }
        }

        if (CollectionUtils.isNotEmpty(reserveTerms)) {
            List<String> reserveTermIds = reserveTerms.stream()
                    .map(OfflineReserveRepayReq.ReserveTerm::getStagePlanNo)
                    .collect(Collectors.toList());
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineRepayReserveDetailService.queryReserveDetailsByPlanNo(reserveTermIds);
            if (CollectionUtils.isNotEmpty(repayReserveDetails)) {
                List<String> reserveNos = repayReserveDetails.stream().map(OfflineRepayReserveDetail::getReserveNo).distinct().collect(Collectors.toList());
                List<OfflineRepayReserveInfo> repayReserveInfo = queryOfflineWorkOrders(reserveNos, RESERVE_STATUS);
                if (CollectionUtils.isNotEmpty(repayReserveInfo)) {
                    RespCode.E_011.exception("存在预约中的分期");

                }
            }
        }
        if (StringUtils.isNotBlank(req.getIsAccountAdjust()) && AccountAdjust.ADJUST.name().equals(req.getIsAccountAdjust())) {
            if (StringUtils.isBlank(req.getAccountAdjustType())
                    || req.getAccountAdjustAmount() == null) {
                RespCode.E_001.exception("预约线下还款调账信息不正确");
            }
        }
    }

    /**
     * 兼容还享花预约还款
     * 1. 如果上游传了预约明细,则校验账期数据是否正确
     * 2. 如果上游未传预约明细,则用账期下的全部待还数据补充预约明细
     *
     * @param req
     */
    private void dealBillReserveRepay(OfflineReserveRepayReq req) {
        String tradeType = req.getTradeType();
        List<String> stmtNos = req.getStmtNos();
        List<OfflineReserveRepayReq.ReserveTerm> reserveTerms = req.getReserveTerms();
        if (TradeType.STMT.name().equals(tradeType)) {
            if (CollectionUtils.isEmpty(stmtNos)) {
                RespCode.E_001.exception("账期数据不能为空");
            }
            if (CollectionUtils.isNotEmpty(reserveTerms)) {
                checkBillReserveTerms(stmtNos, reserveTerms);
            } else {
                req.setReserveTerms(fillBillReserveTerms(req.getUid(), stmtNos, req.getReserveDate(), req.getRepayAmount()));
            }
        }
    }

    /**
     * 1.账单制不能和订单制一起预约
     * 2.预约明细的分期要和在账期内
     *
     * @param stmtNos
     * @param reserveTerms
     */
    private void checkBillReserveTerms(List<String> stmtNos, List<OfflineReserveRepayReq.ReserveTerm> reserveTerms) {
        boolean anyMatch = reserveTerms.stream()
                .anyMatch(reserveTerm -> StringUtils.isBlank(reserveTerm.getStmtNo()) || !stmtNos.contains(reserveTerm.getStmtNo()));
        if (anyMatch) {
            RespCode.E_001.exception("账期数据不正确");
        }

    }

    /**
     * 查询账期下所有未还分期填充预约明细
     *
     * @param uid
     * @param stmtNos
     * @param reserveDate
     * @param repayAmount
     * @return
     */
    private List<OfflineReserveRepayReq.ReserveTerm> fillBillReserveTerms(String uid, List<String> stmtNos, Date reserveDate, Integer repayAmount) {
        List<OfflineReserveRepayReq.ReserveTerm> reserveTerms = Lists.newArrayList();
        Map<String, String> termMap = findStmtMapByUidAndStmtNo(uid, stmtNos);
        if (termMap != null && CollectionUtils.isNotEmpty(termMap.values())) {
            List<LoanTermNewItemFeignV2> termList = findUnSettleTermList(Lists.newArrayList(termMap.values()), stmtNos);
            if (CollectionUtils.isEmpty(termList)) {
                RespCode.E_001.exception("预约账期不正确");
            }
            int unpaidAmtSum = termList.stream().map(LoanTermNewItemFeignV2::getBnpList)
                    .flatMap(Collection::stream).map(LoanBnpNewItemFeignV2::getUnpaidAmt).reduce(Integer::sum).orElse(0);
            if (unpaidAmtSum < repayAmount) {
                RespCode.E_001.exception("预约还款金额不正确");
            }

            termList.forEach(clsTerm -> {
                OfflineReserveRepayReq.ReserveTerm reserveTerm = new OfflineReserveRepayReq.ReserveTerm();
                reserveTerm.setOrderNo(termMap.get(clsTerm.getTermId()));
                reserveTerm.setStagePlanNo(clsTerm.getTermId());
                reserveTerm.setStageNo(Integer.valueOf(clsTerm.getTermNo()));
                reserveTerm.setAmount(clsTerm.getSchdAmt());
                reserveTerm.setRepayAmount(clsTerm.getBnpList().stream().map(LoanBnpNewItemFeignV2::getUnpaidAmt).reduce(Integer::sum).orElse(0));
                reserveTerm.setRepayDate(reserveDate);
                reserveTerm.setStmtNo(clsTerm.getStmtNo());
                reserveTerms.add(reserveTerm);
            });
        }
        return reserveTerms;
    }

    /**
     * 获取用户账期的分期和订单映射
     *
     * @param uid
     * @param stmtNos
     * @return key:termId,value:billNo
     */
    private Map<String, String> findStmtMapByUidAndStmtNo(String uid, List<String> stmtNos) {
        //获取账期列表-过滤pre_sole/sole打标分期
        TNTStmtQueryRespFeign resp = orderInfoService.queryStmtOrder(uid, stmtNos);
        return resp.getStmtList().stream().map(StmtListFeign::getTermList)
                .flatMap(Collection::stream)
                .filter(e -> !FILTER_TERM_TAGS.contains(e.getTagType()))
                .distinct().collect(Collectors.toMap(TermListFeign::getTermId, TermListFeign::getBillNo));
    }

    /**
     * 获取未结清分期列表
     *
     * @param orderNos
     * @param stmtNos
     * @return
     */
    private List<LoanTermNewItemFeignV2> findUnSettleTermList(List<String> orderNos, List<String> stmtNos) {
        List<LoanInfoNewItemFeignV2> orderInfos = orderInfoService.tnqBillByBillNos(orderNos, "T");
        List<LoanTermNewItemFeignV2> termList = orderInfos.stream().map(LoanInfoNewItemFeignV2::getTermList)
                .flatMap(Collection::stream)
                .filter(planInfo -> stmtNos.contains(planInfo.getStmtNo()) &&
                        PLAN_UNPAID_STATUS.contains(planInfo.getTermStatus().name()))
                .collect(Collectors.toList());
        return termList;
    }

    /**
     * 更新预约工单信息
     *
     * @param offlineRepayReserveInfo
     * @param repayAmount
     */
    public void updateReserseInfo(OfflineRepayReserveInfo offlineRepayReserveInfo, Integer repayAmount) {
        if (offlineRepayReserveInfo != null) {
            if (repayAmount != null) {
                // OfflineProcessExt ext = JSONObject.parseObject(offlineRepayReserveInfo.getExtend(), OfflineProcessExt.class);
                // ext.setRepayAmount(repayAmount);
                // offlineRepayReserveInfo.setExtend(JSON.toJSONString(ext));
                offlineRepayReserveInfo.setRepayAmount(repayAmount);
            }
            offlineRepayReserveInfo.setUpdatedAt(null);
            updateByPrimaryKeySelective(offlineRepayReserveInfo);
        }
    }

    /**
     * 更新预约明细信息
     *
     * @param offlineRepayReserveInfo
     * @param req
     */
    public void updateReserveDetail(OfflineRepayReserveInfo offlineRepayReserveInfo, OfflineReserveDetailReq req) {
        if (offlineRepayReserveInfo != null) {
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineRepayReserveDetailService.queryReserveDetailsByReserveNo(offlineRepayReserveInfo.getReserveNo());
            List<OfflineReserveDetailReq.ReserveDetail> reserveDetails = req.getReserveDetails();
            if (CollectionUtils.isNotEmpty(reserveDetails) && CollectionUtils.isNotEmpty(repayReserveDetails)) {
                Map<String, List<OfflineRepayReserveDetail>> detailMap = repayReserveDetails.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetail::getTermId));
                for (OfflineReserveDetailReq.ReserveDetail reserveDetail : reserveDetails) {
                    String stagePlanNo = reserveDetail.getStagePlanNo();
                    if (detailMap.containsKey(stagePlanNo)) {
                        List<OfflineRepayReserveDetail> detailList = detailMap.get(stagePlanNo);
                        for (OfflineRepayReserveDetail offlineRepayReserveDetail : detailList) {
                            offlineRepayReserveDetail.setRepayAmount(reserveDetail.getRepayAmount());
                            offlineRepayReserveDetail.setUpdatedAt(null);
                            offlineRepayReserveDetailService.updateByPrimaryKeySelective(offlineRepayReserveDetail);
                        }
                    }
                }
            }
        }
    }

    /**
     * 异常抛出
     *
     * @param name
     * @param msg
     * @throws ProcessException
     */
    public void exception(String name, String msg) throws ProcessException {
        throw new ProcessException(name, msg, new Object[0]);
    }

    public List<OfflineReserveRepayQueryResp.ReserveRepayDetail> convertRepayDetails(List<OfflineRepayReserveInfo> reserveInfos) {
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> repayDetails = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(reserveInfos)) {
            List<String> reserveNos = reserveInfos.stream().map(OfflineRepayReserveInfo::getReserveNo).collect(Collectors.toList());
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineRepayReserveDetailService.queryReserveDetailsByReserveNos(reserveNos);
            Map<String, List<OfflineRepayReserveDetail>> reserveDetailMap = repayReserveDetails.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetail::getReserveNo));

            for (OfflineRepayReserveInfo reserveInfo : reserveInfos) {
                OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();

                OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = new OfflineRepayReserveInfoItem();
                BeanUtils.copyProperties(reserveInfo, offlineRepayReserveInfoItem);
                offlineRepayReserveInfoItem.setCreatorId(reserveInfo.getCreatedId());
                reserveRepayDetail.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem);

                String reserveNo = reserveInfo.getReserveNo();
                reserveRepayDetail.setReserveNo(reserveNo);
                if (reserveDetailMap != null && reserveDetailMap.containsKey(reserveNo)) {
                    List<OfflineRepayReserveDetail> reserveDetails = reserveDetailMap.get(reserveNo);
                    List<OfflineRepayReserveDetailItem> repayReserveDetailItems = Lists.newArrayList();
                    reserveDetails.forEach(repayDetail -> {
                        OfflineRepayReserveDetailItem reserveDetailItem = new OfflineRepayReserveDetailItem();
                        BeanUtils.copyProperties(repayDetail, reserveDetailItem);
                        reserveDetailItem.setOrderNo(repayDetail.getBillNo());
                        reserveDetailItem.setStagePlanNo(repayDetail.getTermId());
                        reserveDetailItem.setStageNo(repayDetail.getTermNo());
                        repayReserveDetailItems.add(reserveDetailItem);
                    });
                    reserveRepayDetail.setOfflineRepayReserveDetailItems(repayReserveDetailItems);
                }
                repayDetails.add(reserveRepayDetail);
            }
        }
        return repayDetails;
    }

    public List<OfflineRepayReserveInfo> queryReserveInfosByExample(OfflineReserveRepayQueryReq req) {
        OfflineRepayReserveInfoExample example = new OfflineRepayReserveInfoExample();
        OfflineRepayReserveInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
        if (StringUtils.isNotBlank(req.getName())) {
            criteria.andNameLike(req.getName());
        }
        if (StringUtils.isNotBlank(req.getMobile())) {
            criteria.andMobileEqualTo(req.getMobile());
        }
        if (StringUtils.isNotBlank(req.getReserveNo())) {
            criteria.andReserveNoEqualTo(req.getReserveNo());
        }
        if (StringUtils.isNotBlank(req.getReserveChannel())) {
            criteria.andReserveChannelEqualTo(req.getReserveChannel());
        }
        if (StringUtils.isNotBlank(req.getOperator())) {
            criteria.andOperatorLike(req.getOperator());
        }
        if (req.getReserveStartDate() != null) {
            criteria.andReserveDateGreaterThanOrEqualTo(req.getReserveStartDate());
        }
        if (req.getReserveEndDate() != null) {
            criteria.andReserveDateLessThanOrEqualTo(req.getReserveEndDate());
        }
        if (CollectionUtils.isNotEmpty(req.getReserveStatus())) {
            criteria.andReserveStatusIn(req.getReserveStatus());
        }
        example.setOrderByClause("reserve_date desc");
        return repayReserveInfoMapper.selectByExampleWithBLOBs(example);
    }

    public void updateReverseInfo(OfflineRepayReserveInfo offlineRepayReserveInfo, OfflineReserveRepayReq req) {
        if (offlineRepayReserveInfo != null) {
            if (StringUtils.isNotBlank(req.getReserveStatus())) {
                offlineRepayReserveInfo.setReserveStatus(req.getReserveStatus());
            }
            if (req.getRemark() != null) {
                offlineRepayReserveInfo.setRemark(req.getRemark());
            }
            if (StringUtils.isNotBlank(req.getExtend())) {
                offlineRepayReserveInfo.setExtend(req.getExtend());
            }
            if (StringUtils.isNotBlank(req.getOperator())) {
                offlineRepayReserveInfo.setOperator(req.getOperator());
            }
            if (StringUtils.isNotBlank(req.getErrorCode())) {
                offlineRepayReserveInfo.setErrorCode(req.getErrorCode());
            }
            if (StringUtils.isNotBlank(req.getErrorMsg())) {
                offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
            }
            updateReserseInfo(offlineRepayReserveInfo, req.getRepayAmount());
        }
    }

    /**
     * 根据预约单号和状态查询符合条件工单
     *
     * @param reserveNos
     * @param status
     * @return
     */
    private List<OfflineRepayReserveInfo> queryOfflineWorkOrders(List<String> reserveNos, List<String> status) {
        OfflineRepayReserveInfoExample example = new OfflineRepayReserveInfoExample();
        example.createCriteria().andReserveNoIn(reserveNos).andReserveStatusIn(status);
        return repayReserveInfoMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 预约单号查询
     *
     * @param example
     * @return
     */
    public List<OfflineRepayReserveInfo> queryOfflineRepayReserveInfos(OfflineRepayReserveInfoExample example) {
        return repayReserveInfoMapper.selectByExampleWithBLOBs(example);
    }

    public int countByExample(OfflineRepayReserveInfoExample example) {
        return repayReserveInfoMapper.countByExample(example);
    }

    /**
     * 预约单是否已经生成了线下还款工单号
     *
     * @param reserveNo
     * @return
     */
    public OfflineRepayReserveInfo offlineWorkOrderNoExists(String reserveNo) {
        OfflineRepayReserveInfoExample example = new OfflineRepayReserveInfoExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        return repayReserveInfoMapper.selectByExampleWithBLOBs(example).get(0);
    }

    /**
     * 预约单是否已经生成了线下还款工单号
     *
     * @param workOrderNo 线下还款工单号
     * @return OfflineRepayReserveProcess
     */
    public OfflineRepayReserveProcess finReserveInfoByWorkOrderNo(String workOrderNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andOfflineRepayWorkNoEqualTo(workOrderNo);
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineRepayReserveProcessMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(offlineRepayReserveProcesses)) {
            return offlineRepayReserveProcesses.get(0);
        }
        return null;
    }

    public int updateByExampleSelective(OfflineRepayReserveInfo record, OfflineRepayReserveInfoExample example) {
        return repayReserveInfoMapper.updateByExampleSelective(record, example);
    }

    public int updateByPrimaryKeySelective(OfflineRepayReserveInfo record) {
        return repayReserveInfoMapper.updateByPrimaryKeySelective(record);
    }

    public void insert(OfflineRepayReserveInfo record) {
        Date now = new Date();
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        repayReserveInfoMapper.insertSelective(record);
    }

    /**
     * 将loan预约信息同步到ao
     *
     * @param externalData
     */
    public void syncReserveInfoFromLoan(String externalData) {
        // 解析参数
        // 获取同步类型
        // 访问loancore获取预约信息
        // ao中是否存在：不存在-保存，存在不一致-告警，存在且一致-不处理

        if (StringUtils.isBlank(externalData)) {
            throw new CjjClientException(1005, BATCH_RETRY_PARAM_ERR);
        }
        SyncReserveInfoExternalData syncReserveInfoExternalData = JSON.parseObject(externalData, SyncReserveInfoExternalData.class);
        String syncType = syncReserveInfoExternalData.getSyncType();
        Integer pageSize = Objects.nonNull(syncReserveInfoExternalData.getPageSize()) ? syncReserveInfoExternalData.getPageSize() : OfflineReserveConstants.PAGE_SIZE;
        OfflineReserveRepayPageQueryReq req = new OfflineReserveRepayPageQueryReq();
        req.setPageSize(pageSize);
        if (SyncTypeEnum.DAY.name().equals(syncType)) {
            Date startDate = StringUtils.isNotBlank(syncReserveInfoExternalData.getStartDate()) ? DateUtil.conver2Date(syncReserveInfoExternalData.getStartDate()) : DateUtil.getStartOfToday();
            req.setReserveStartDate(startDate);
            if (StringUtils.isNotBlank(syncReserveInfoExternalData.getEndDate())) {
                req.setReserveEndDate(DateUtil.conver2Date(syncReserveInfoExternalData.getEndDate()));
            }
        }
        Integer pageNo = 1;
        Integer totalCount = 0;
        AtomicInteger syncCount = new AtomicInteger(0);
        AtomicInteger sameCount = new AtomicInteger(0);
        AtomicInteger diffCount = new AtomicInteger(0);
        while (true) {
            req.setPageNo(pageNo);
            OfflineReserveRepayPageQueryResp offlineReserveRepayPageQueryResp = covertLoan2AoPageQuery(req);
            if (CollectionUtils.isNotEmpty(offlineReserveRepayPageQueryResp.getDetails())) {
                totalCount += offlineReserveRepayPageQueryResp.getDetails().size();
                // 同步到ao
                offlineReserveRepayPageQueryResp.getDetails().forEach(detail -> syncReserveInfoToAo(detail, syncCount, sameCount, diffCount));
            }
            if (pageNo >= offlineReserveRepayPageQueryResp.getTotalPageNum()) {
                log.info("syncReserveInfoFromLoan处理完成，总数量[{}], 同步数量[{}], 一致数量[{}], 不一致数量[{}]", totalCount, syncCount.intValue(), sameCount.intValue(), diffCount.intValue());
                break;
            }
            pageNo++;
        }


    }

    /**
     * 将loan预约信息同步到ao
     *
     * @param detail
     * @param syncCount
     * @param sameCount
     * @param diffCount
     */
    private void syncReserveInfoToAo(OfflineReserveRepayQueryResp.ReserveRepayDetail detail, AtomicInteger syncCount, AtomicInteger sameCount, AtomicInteger diffCount) {
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = detail.getOfflineRepayReserveInfoItem();
        List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems = detail.getOfflineRepayReserveDetailItems();
        // 获取ao记录
        OfflineReserveRepayQueryReq queryReq = OfflineReserveRepayQueryReq.builder().reserveNo(detail.getReserveNo()).build();
        OfflineReserveRepayQueryResp offlineReserveRepayQueryResp = queryOfflineRepayReserveInfo(queryReq);
        if (CollectionUtils.isEmpty(offlineReserveRepayQueryResp.getDetails())) {
            log.info("预约单号[{}], 不存在,同步到ao", detail.getReserveNo());
            // 不存在-保存
            OfflineRepayReserveInfo reserveInfo = convertToReserveInfo(offlineRepayReserveInfoItem);
            List<OfflineRepayReserveDetail> offlineRepayReserveDetails = convertToOfflineRepayReserveDetails(offlineRepayReserveDetailItems, offlineRepayReserveInfoItem);
            saveReverseInfo(reserveInfo, offlineRepayReserveDetails);
            syncCount.addAndGet(1);
        } else {
            // 存在-比较
            OfflineReserveRepayQueryResp.ReserveRepayDetail offlineReserveRepayDetail = offlineReserveRepayQueryResp.getDetails().get(0);
            OfflineRepayReserveInfoItem reserveInfoItemFromAO = offlineReserveRepayDetail.getOfflineRepayReserveInfoItem();
            List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItemsFromAO = offlineReserveRepayDetail.getOfflineRepayReserveDetailItems();
            //预约记录校验
            boolean reserveInfoMatch = reconReserveInfo(detail.getReserveNo(), offlineRepayReserveInfoItem, reserveInfoItemFromAO);
            //预约明细校验
            boolean reserveDetailMatch = reconReserveDetails(detail.getReserveNo(), offlineRepayReserveDetailItems, offlineRepayReserveDetailItemsFromAO);
            if (reserveInfoMatch && reserveDetailMatch) {
                log.info("预约单号[{}], 一致", detail.getReserveNo());
                sameCount.addAndGet(1);
            } else {
                log.info("预约单号[{}], 不一致", detail.getReserveNo());
                diffCount.addAndGet(1);
            }
        }
    }

    /**
     * 将loan预约明细信息转换为ao预约信息
     *
     * @param offlineRepayReserveDetailItems
     * @param offlineRepayReserveInfoItem
     * @return
     */
    private List<OfflineRepayReserveDetail> convertToOfflineRepayReserveDetails(List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems, OfflineRepayReserveInfoItem offlineRepayReserveInfoItem) {
        List<OfflineRepayReserveDetail> offlineRepayReserveDetails = Lists.newArrayList();
        offlineRepayReserveDetailItems.forEach(reserveDetailItem -> {
            OfflineRepayReserveDetail reserveDetail = BeanCopyUtil.depthCopy(reserveDetailItem, OfflineRepayReserveDetail.class);
            reserveDetail.setBillNo(reserveDetailItem.getOrderNo());
            reserveDetail.setTermId(reserveDetailItem.getStagePlanNo());
            reserveDetail.setTermNo(reserveDetailItem.getStageNo());
            reserveDetail.setCreatedBy(Constants.SYS_AUTO);
            reserveDetail.setUpdatedBy(Constants.SYS_AUTO);
            reserveDetail.setUid(offlineRepayReserveInfoItem.getUid());
            offlineRepayReserveDetails.add(reserveDetail);
        });
        return offlineRepayReserveDetails;
    }

    /**
     * 将loan预约信息转换为ao预约信息
     *
     * @param offlineRepayReserveInfoItem
     * @return
     */
    private OfflineRepayReserveInfo convertToReserveInfo(OfflineRepayReserveInfoItem offlineRepayReserveInfoItem) {
        OfflineRepayReserveInfo reserveInfo = BeanCopyUtil.depthCopy(offlineRepayReserveInfoItem, OfflineRepayReserveInfo.class);
        reserveInfo.setCreatedId(offlineRepayReserveInfoItem.getCreatorId());
        reserveInfo.setCreatedBy(Constants.SYS_AUTO);
        reserveInfo.setUpdatedBy(Constants.SYS_AUTO);
        return reserveInfo;
    }
}


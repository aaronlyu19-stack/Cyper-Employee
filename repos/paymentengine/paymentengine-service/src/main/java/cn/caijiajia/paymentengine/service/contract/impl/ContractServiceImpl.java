package cn.caijiajia.paymentengine.service.contract.impl;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.contract.common.req.ContractCreatedReq;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.customercenter.base.req.card.ContractSaveReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.CreatedContractReq;
import cn.caijiajia.paymentengine.common.request.RealNameCreateCardContract;
import cn.caijiajia.paymentengine.common.response.CreatedContractResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractExtInfo;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractTrans;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.ContractSignFeignClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.service.contract.IContractTransService;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/07 14:05
 */
@Service
@Slf4j
public class ContractServiceImpl implements IContractService {

    public static final String BINDCARD_STEP = "BINDCARD_STEP";
    public static final String STATUS_S= "S";

    public static final String HB = "hb";
    public static final String REAL_NAME_AUTH_PASS= "REAL_NAME_AUTH_PASS";
//    public static final String REAL_NAME_AUTH_REJECT= "REAL_NAME_AUTH_REJECT";

    @Autowired
    private ContractSignFeignClient contractSignFeignClient;
    @Autowired
    private ICardClient cardClient;
    @Autowired
    private IContractTransService contractTransService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    /**
     * 协议生成
     * @param createdContractReq
     * @return
     */
    @Override
    public CreatedContractResp createdContract(CreatedContractReq createdContractReq) {
        Map<String, Object> sceneParamMap = createdContractReq.getSceneParamMap();
        if(MapUtils.isEmpty(sceneParamMap)){
            sceneParamMap = Maps.newHashMap();
        }
        sceneParamMap.put("signDay",createdContractReq.getSignDate());
        ContractCreatedRespV2 contractCreatedRespV2 = contractSignFeignClient.commonContract(ContractCreatedReq.builder()
                .uid(createdContractReq.getUid())
                .bizSerial(createdContractReq.getBizSerial())
                .reqSerial(createdContractReq.getBizSerial())
                .signDate(createdContractReq.getSignDate())
                .sceneType(createdContractReq.getContractCode())
                .scenePeriods(Lists.newArrayList(createdContractReq.getContractSubCode()))
                .sceneParamMap(sceneParamMap)
                .build());
        if(contractCreatedRespV2 == null || CollectionUtils.isEmpty(contractCreatedRespV2.getSnapshotRespList())){
            CreatedContractResp contractResp = CreatedContractResp.builder().build();
            contractResp.setHbCode(HBCode.HBCODE_DEFAULT_CODE.getCode());
            contractResp.setMessage("协议返回异常");
            return contractResp;
        }
        List<CreatedContractResp.ContractInfo> contractInfoList = Lists.newArrayList();
        contractCreatedRespV2.getSnapshotRespList().forEach( item -> {
            contractInfoList.add(CreatedContractResp.ContractInfo.builder()
                    .bizSerial(item.getBizSerial())
                    .contractPath(item.getContractPath())
                    .contractStatus(item.getTemplateStatus())
                    .templateCode(item.getTemplateCode())
                    .build());
        });
        CreatedContractResp contractResp = CreatedContractResp.builder().contractList(contractInfoList).build();
        contractResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
        contractResp.setMessage(HBCode.HBCODE_SUCCESS_CODE.getMsg());
        return contractResp;
    }

    /**
     * 创建协议
     * 1、获取用户实名信息
     * 2、已实名，调用协议系统生成协议
     * 3、保存协议生成记录PROCESSING状态
     * 4、未实名，保存协议生成记录INIT状态
     * 5、
     * @param cardContractBo 绑卡协议参数
     */
    @Override
    public void createCardContract(CardContractBo cardContractBo) {
        try {
            //生成绑卡协议记录
            ContractTrans contractTrans = buildContractTrans(cardContractBo);
            contractTransService.insert(contractTrans);

            //获取用户实名信息
            if(cardContractBo.getRealNameFinished() == null){
                cardContractBo.setRealNameFinished(false);
                UserRealInfo userRealInfo = cardClient.getUserRealInfo(cardContractBo.getUid());
                if(userRealInfo != null && cardContractBo.getUid().equals(userRealInfo.getUid())){
                    cardContractBo.setRealNameFinished(true);
                }
            }

            //已实名，调用协议系统生成协议
            if(Boolean.TRUE.equals(cardContractBo.getRealNameFinished())){
                contractSignFeignClient.commonContractV2(buildContract(contractTrans));
                contractTransService.updByTransSerial(contractTrans.getTransSerial(),ContractTrans.builder()
                        .contractStatus(ContractStatusEnum.PROCESSING)
                        .build());
                return;
            }
            //未实名，更新为待实名状态
            contractTransService.updByTransSerial(contractTrans.getTransSerial(),ContractTrans.builder()
                    .contractStatus(ContractStatusEnum.PRE_REAL_NAME)
                    .build());
        }catch (Exception e){
            //打印日志。进行监控，监控后补推送
            MetricsLogger.logJson(CommonConst.PAYMENTENGINE_CARD_CONTRACT_ERROR,cardContractBo);
            log.warn(e.getMessage());
        }
    }

    /**
     * 异常数据修复
     * 查询协议生成结果
     * 更新协议生成记录状态
     * 同步协议号至客户中心
     * @param size 数据量
     * @param transSerialList 协议生成业务流水号
     */
    @Override
    public void contractResultQueryJob(Integer size, Integer dayNum,List<String> transSerialList) {
        //不为空时，是异常数据处理，调用协议异常时该数据有值。
        //异常数据重新发起生成协议请求
        if(CollectionUtils.isNotEmpty(transSerialList)){
            List<ContractTrans> contractTransList = contractTransService.selectByTransSerialList(transSerialList);
            //无记录
            if(CollectionUtils.isNotEmpty(contractTransList)){
                //生成协议并更新状态
                contractTransList.forEach(contractTrans -> {
                    CardWrapper cardWrapper = cardClient.getCardByCardNoAndUid(contractTrans.getCardNo(), contractTrans.getUid(), false);
                    if(cardWrapper != null && cardWrapper.getCard() != null && StringUtils.isNotBlank(cardWrapper.getCard().getCardId())){
                        contractTrans.setAuthTime(DateUtil.getNowDate());
                        contractTrans.setCardId(cardWrapper.getCard().getCardId());
                        contractSignFeignClient.commonContractV2(buildContract(contractTrans));
                        contractTransService.updByTransSerial(contractTrans.getTransSerial(),ContractTrans.builder()
                                .contractStatus(ContractStatusEnum.PROCESSING)
                                .authTime(contractTrans.getAuthTime())
                                .cardId(contractTrans.getCardId())
                                .build());
                    }

                });
            }
        }


        //查询协议结果
        List<ContractTrans> contractTransList = contractTransService.selectForShardingJob(size,dayNum, ContractStatusEnum.PROCESSING);
        if(CollectionUtils.isEmpty(contractTransList)){
            return;
        }
        contractTransList.forEach(contractTrans -> {
            ContractCreatedRespV2 contractCreatedRespV2 = contractSignFeignClient.querySnapshotsInfo(contractTrans.getUid(), contractTrans.getTransSerial());
            if(contractCreatedRespV2 != null && CollectionUtils.isNotEmpty(contractCreatedRespV2.getSnapshotRespList())){
                List<ContractCreatedRespV2.SnapshotResp> contractList = contractCreatedRespV2.getSnapshotRespList();
                if(contractList.stream().allMatch(item -> StringUtils.isNotBlank(item.getStatus()) && STATUS_S.equals(item.getStatus()))){
                    List<String> templateCodeList = contractList.stream().map(ContractCreatedRespV2.SnapshotResp::getTemplateCode).distinct().collect(Collectors.toList());
                    //同步协议号至客户中心
                    Boolean syncResult = customerCenterFeignClient.syncContract(buildSyncContract(contractTrans,contractList));
                    if(Boolean.TRUE.equals(syncResult)){
                        //更新数据库状态
                        contractTransService.updByTransSerial(contractTrans.getTransSerial(),ContractTrans.builder()
                                .contractStatus(ContractStatusEnum.SUCCESS)
                                .templateCodes(JSON.toJSONString(templateCodeList))
                                .notifyResult(Boolean.TRUE)
                                .build());
                    }
                }
            }
        });
    }

    /**
     * 绑卡协议生成
     * @param realNameCreateCardContract 请求对象
     * @return 结果
     */
    @Override
    public BaseResp realNameCreateCardContract(RealNameCreateCardContract realNameCreateCardContract) {

        //查询待生成协议记录
        List<ContractTrans> contractTransList = contractTransService.selectByUid(realNameCreateCardContract.getUid(),
                realNameCreateCardContract.getIdentificationNo(), Lists.newArrayList(ContractStatusEnum.INIT,ContractStatusEnum.PRE_REAL_NAME,ContractStatusEnum.REAL_NAME_FAIL), realNameCreateCardContract.getChannel());

        //无记录
        if(CollectionUtils.isEmpty(contractTransList)){
            return RespUtil.createSuccessResp();
        }

        //实名未通过，置为实名未通过
        if(!realNameCreateCardContract.getRealNameStatus().isSuccessStatus()){
            contractTransList.stream().filter(item -> item.getContractStatus().isPreRealName())
                    .forEach(contractTrans -> {
                        ContractTrans updTrans = ContractTrans.builder()
                                .contractStatus(ContractStatusEnum.REAL_NAME_FAIL)
                                .build();
                        if(StringUtils.isNotBlank(realNameCreateCardContract.getFailureDesc())){
                            updTrans.setExtInfo(contractTrans.fetchExtInfo());
                            updTrans.fetchExtInfo().setFailMessage(realNameCreateCardContract.getFailureDesc());

                        }
                        contractTransService.updByTransSerial(contractTrans.getTransSerial(),updTrans);

            });
            return RespUtil.createSuccessResp();
        }

        //实名通过，生成协议并更新状态
        contractTransList.forEach(contractTrans -> {
            CardWrapper cardWrapper = cardClient.getCardByCardNoAndUid(contractTrans.getCardNo(), contractTrans.getUid(), false);
            if(cardWrapper == null || cardWrapper.getCard() == null || StringUtils.isBlank(cardWrapper.getCard().getCardId())){
                throw PEExceptionUtils.newServerException(HBCode.REAL_NAME_CARD_CONTRACT_ERROR);
            }
            contractTrans.setAuthTime(DateUtil.getNowDate());
            contractTrans.setCardId(cardWrapper.getCard().getCardId());
            contractSignFeignClient.commonContractV2(buildContract(contractTrans));
            contractTransService.updByTransSerial(contractTrans.getTransSerial(),ContractTrans.builder()
                    .contractStatus(ContractStatusEnum.PROCESSING)
                    .authTime(contractTrans.getAuthTime())
                    .cardId(contractTrans.getCardId())
                    .build());
        });
        return RespUtil.createSuccessResp();
    }

    /**
     * 构建同步协议号请求对象
     * @param contractTrans
     * @param contractList
     * @return
     */
    private ContractSaveReq buildSyncContract(ContractTrans contractTrans, List<ContractCreatedRespV2.SnapshotResp> contractList) {

        List<ContractSaveReq.ContractInfo> contractInfoList = Lists.newArrayList();

        //对协议列表循环
        contractList.forEach(item -> {
            contractInfoList.add(ContractSaveReq.ContractInfo.builder()
                    .contractName(item.getTemplateCode())
                    .contractSerial(contractTrans.getContractSerial())
                    .contractVersion(Objects.toString(item.getTemplateVersion(),null))
                    .build());
        });
        return ContractSaveReq.builder()
                .cardId(contractTrans.getCardId())
                .uid(contractTrans.getUid())
                .contractInfoList(contractInfoList)
                .build();
    }

    /**
     * 构建协议创建请求对象
     * @param contractTrans 议生成记录对象
     * @return 协议创建请求对象
     */
    private CommonContractCreatedV2Req buildContract(ContractTrans contractTrans) {
        CommonContractCreatedV2Req commonContractCreatedV2Req = new CommonContractCreatedV2Req();
        commonContractCreatedV2Req.setReqSerial(contractTrans.getTransSerial());
        commonContractCreatedV2Req.setContractSerial(contractTrans.getContractSerial());
        commonContractCreatedV2Req.setBizSerial(contractTrans.getTransSerial());
        commonContractCreatedV2Req.setUid(contractTrans.getUid());
        commonContractCreatedV2Req.setChannel(contractTrans.fetchExtInfo().getChannel());
        commonContractCreatedV2Req.setSceneType(contractTrans.getSceneType());
        commonContractCreatedV2Req.setScenePeriod(contractTrans.getScenePeriod());
        commonContractCreatedV2Req.setCommonCardId(contractTrans.getCardId());
        commonContractCreatedV2Req.setSignDate(contractTrans.getAuthTime());


        commonContractCreatedV2Req.setIv(contractTrans.fetchExtInfo().getIv());
        commonContractCreatedV2Req.setAppMarket(contractTrans.fetchExtInfo().getAppMarket());
        commonContractCreatedV2Req.setOperationSystem(contractTrans.fetchExtInfo().getOperationSystem());

        return commonContractCreatedV2Req;
    }

    /**
     * 构建协议生成记录对象
     * @param cardContractBo 协议Bo
     * @return 议生成记录对象
     */
    private ContractTrans buildContractTrans(CardContractBo cardContractBo) {

        String channel = calParameter(ParameterThreadLocal.getRequestChannel(),cardContractBo.getExtInfo(),CommonConst.R_C);
        ContractExtInfo contractExtInfo = ContractExtInfo.builder()
                .channel(channel)
                .appMarket(calParameter(ParameterThreadLocal.getAppMarket(),cardContractBo.getExtInfo(),CommonConst.APP_MARKET))
                .iv(calParameter(Objects.toString(ParameterThreadLocal.getIv(),null),cardContractBo.getExtInfo(),CommonConst.IV))
                .operationSystem(calParameter(ParameterThreadLocal.getOs(),cardContractBo.getExtInfo(),CommonConst.OPERATION_SYSTEM))
                .build();

        int length = cardContractBo.getCardNo().length();
        return ContractTrans.builder()
                .transSerial(StringUtils.isBlank(cardContractBo.getTransSerial()) ? IDUtils.genUUID() : cardContractBo.getTransSerial())
                .contractSerial(cardContractBo.getCardId().replace("PRE-","") + "_" + cardContractBo.getCardNo().substring(length-4,length))
                .uid(cardContractBo.getUid())
                .cardId(cardContractBo.getCardId())
                .cardNo(cardContractBo.getCardNo())
                .certificateNo(cardContractBo.getCertificateNo())
                .sceneType(BINDCARD_STEP)
                .authTime(DateUtil.getNowDate())
                .blocked(Boolean.TRUE)
                .notifyResult(Boolean.FALSE)
                .channel(channel)
                .extInfo(contractExtInfo)
                .contractStatus(ContractStatusEnum.INIT)
                .build();
    }

    /**
     * 渠道获取
     * @return value
     */
    private String calParameter(String oriValue,Map<String,Object> extInfo,String mapKey) {
        if(StringUtils.isNotBlank(oriValue)){
            return oriValue;
        }
        if(MapUtils.isNotEmpty(extInfo)){
            String resValue = (String) extInfo.get(mapKey);
            if(StringUtils.isNotBlank(resValue)){
                return resValue;
            }
        }
        if(CommonConst.R_C.equals(mapKey)){
            return HB;
        }
        return null;
    }
}

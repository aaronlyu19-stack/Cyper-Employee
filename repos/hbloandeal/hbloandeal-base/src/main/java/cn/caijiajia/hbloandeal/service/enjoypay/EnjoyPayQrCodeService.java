package cn.caijiajia.hbloandeal.service.enjoypay;


import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.constant.OpenAccountStatus;
import cn.caijiajia.debitaccountengine.common.bo.QrCodePwdNotice;
import cn.caijiajia.debitaccountengine.common.bo.QrCodeTransNotice;
import cn.caijiajia.debitaccountengine.common.constant.MsgConstant;
import cn.caijiajia.debitaccountengine.common.constant.ResultStatusEnum;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.req.QrCodeConfirmPwdReq;
import cn.caijiajia.debitaccountengine.common.req.QrCodeReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.common.resp.QrCodeResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.debitaccountengine.feignclient.QrCodeFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.constant.EnjoyPayConstant;
import cn.caijiajia.hbloandeal.common.bo.QuickAction;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.req.enjoypay.QrcodePwdVoucherReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.QrCodeInfoResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.QrCodePwdInfoResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.QrCodeTradeResultResp;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.domain.QrcodePayTransLog;
import cn.caijiajia.hbloandeal.domain.QrcodePayTransLogExample;
import cn.caijiajia.hbloandeal.domain.QrcodePwdDisplayLog;
import cn.caijiajia.hbloandeal.domain.QrcodePwdDisplayLogExample;
import cn.caijiajia.hbloandeal.enjoypay.FetchQRCodeReq;
import cn.caijiajia.hbloandeal.enjoypay.FetchQRCodeResultReq;
import cn.caijiajia.hbloandeal.mapper.QrcodePayTransLogMapper;
import cn.caijiajia.hbloandeal.mapper.QrcodePwdDisplayLogMapper;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loan.common.constants.bill.AmountTypeEnum;
import cn.caijiajia.loan.common.req.bill.BillSummaryReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.bill.BillSummaryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.userauth.common.constants.SceneEnum;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import cn.caijiajia.userauth.common.req.VerifyOtpReq;
import cn.caijiajia.userauth.common.resp.TradeVerifyTypeResp;
import cn.caijiajia.userauth.common.resp.VerifyOtpResult;
import cn.caijiajia.userauth.feignclient.UserauthFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EnjoyPayQrCodeService {

    @Autowired
    private Configs configs;

    @Autowired
    private QrcodePayTransLogMapper transLogMapper;

    @Autowired
    private QrcodePwdDisplayLogMapper pwdDisplayLogMapper;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private QrCodeFeignClient qrCodeFeignClient;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LoanBillFeignClientProxy loanFeignClient;

    @Autowired
    private UserauthFeignClient userauthFeignClient;

    /**
     * 获取二维码
     */
    public QrCodeInfoResp fetchQrCode(String uid, String accountType, String deviceId, String longitude, String latitude) {
        EnjoyPayQrCodeConfig qrCodeConfig = configs.getQrCodeConfig();
        QrCodeInfoResp resp = new QrCodeInfoResp();
        QrCodeResp qrCodeResp = null;
        boolean identification = false;
        //对经纬度 非空判断
        if (StringUtil.isNullOrEmpty(longitude) || StringUtil.isNullOrEmpty(latitude)) {
            resp.setStatus(false);
            resp.setRetMsg(qrCodeConfig.getErrorContent());
            return resp;
        }
        //安卓10系统，deviceId有可能获取不到，服务端暂做兼容处理
        if (StringUtil.isNullOrEmpty(deviceId)) {
            deviceId = ParameterThreadLocal.getCjjId();
        }
        if (DebitAccountChannel.BXBANK.name().equals(accountType)) {
            try {
                QrCodeReq req = new QrCodeReq();
                req.setUid(uid);
                req.setQrValidTime(qrCodeConfig.getQrValidTime());
                req.setDebitAccountBank(DebitAccountChannel.valueOf(accountType));
                req.setExtField(buildExtField(deviceId, longitude, latitude));
                TradeVerifyTypeResp verifyTypeResp = null;
                boolean needPassword = false;
                try {
                    //获取该用户是否需要交易密码组建
                    verifyTypeResp = userauthFeignClient.getTradeVerifyType(UsageSubScene.ENJOY_PAY);
                    needPassword = verifyTypeResp.isDealPassword();
                } catch (Exception e) {
                    log.warn("userauth 系统异常： uid:" + uid, e);
                }
                req.setNeedPassword(needPassword);
                qrCodeResp = qrCodeFeignClient.fetchQrCode(req);
                if (qrCodeResp != null && qrCodeResp.getSuccess()) {
                    identification = true;
                }
            } catch (Exception e) {
                log.warn("二维码获取失败 uid:" + uid, e);
            }
        }
        if (identification) {
            resp.setQrNo(qrCodeResp.getQrNo());
            resp.setQrValidTime(qrCodeConfig.getReTryTime());
            resp.setRetMsg(qrCodeResp.getRetMsg());
            resp.setStatus(qrCodeResp.getSuccess());
            resp.setTradeSeqNo(qrCodeResp.getTradeSeqNo());
            resp.setNeedPassword(qrCodeResp.getNeedPassword());
        } else {
            resp.setStatus(false);
            resp.setRetMsg(qrCodeConfig.getErrorContent());
        }
        return resp;
    }

    /**
     * 获取二维码
     */
    public QrCodeInfoResp fetchQrCodeForPost(String uid, FetchQRCodeReq qrCodeReq) {
        String longitude = qrCodeReq.getLongitude();
        String latitude = qrCodeReq.getLatitude();
        String deviceId = qrCodeReq.getDeviceId();
        String accountType = qrCodeReq.getAccountType();
        EnjoyPayQrCodeConfig qrCodeConfig = configs.getQrCodeConfig();
        QrCodeInfoResp resp = new QrCodeInfoResp();
        QrCodeResp qrCodeResp = null;
        boolean identification = false;
        //对经纬度 非空判断
        if (StringUtil.isNullOrEmpty(longitude) || StringUtil.isNullOrEmpty(latitude)) {
            resp.setStatus(false);
            resp.setRetMsg(qrCodeConfig.getErrorContent());
            return resp;
        }
        //安卓10系统，deviceId有可能获取不到，服务端暂做兼容处理
        if (StringUtil.isNullOrEmpty(deviceId)) {
            deviceId = ParameterThreadLocal.getCjjId();
        }
        if (DebitAccountChannel.BXBANK.name().equals(accountType)) {
            try {
                QrCodeReq req = new QrCodeReq();
                req.setUid(uid);
                req.setQrValidTime(qrCodeConfig.getQrValidTime());
                req.setDebitAccountBank(DebitAccountChannel.valueOf(accountType));
                req.setExtField(buildExtField(deviceId, longitude, latitude));
                TradeVerifyTypeResp verifyTypeResp = null;
                boolean needPassword = false;
                try {
                    //获取该用户是否需要交易密码组建
                    verifyTypeResp = userauthFeignClient.getTradeVerifyType(UsageSubScene.ENJOY_PAY);
                    needPassword = verifyTypeResp.isDealPassword();
                } catch (Exception e) {
                    log.warn("userauth 系统异常： uid:" + uid, e);
                }
                req.setNeedPassword(needPassword);
                qrCodeResp = qrCodeFeignClient.fetchQrCode(req);
                if (qrCodeResp != null && qrCodeResp.getSuccess()) {
                    identification = true;
                }
            } catch (Exception e) {
                log.warn("二维码获取失败 uid:" + uid, e);
            }
        }
        if (identification) {
            resp.setQrNo(qrCodeResp.getQrNo());
            resp.setQrValidTime(qrCodeConfig.getReTryTime());
            resp.setRetMsg(qrCodeResp.getRetMsg());
            resp.setStatus(qrCodeResp.getSuccess());
            resp.setTradeSeqNo(qrCodeResp.getTradeSeqNo());
            resp.setNeedPassword(qrCodeResp.getNeedPassword());
        } else {
            resp.setStatus(false);
            resp.setRetMsg(qrCodeConfig.getErrorContent());
        }
        return resp;
    }

    private static String buildExtField(String deviceId, String longitude, String latitude) {
        Map<String, String> extField = Maps.newHashMap();
        extField.put("deviceType", "1");
        extField.put("sourceIP", ParameterThreadLocal.getRemoteAddr());
        extField.put("deviceId", deviceId);
        /** 格式：纬度/经度 + 表示北纬、东经 - 表示南纬、西经*/
        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#.00");
        //纬度
        double latitudeD = Double.valueOf(df.format(Double.valueOf(latitude)));
        if (latitudeD > 0) {
            sb.append("+").append(latitudeD);
        } else {
            sb.append(latitudeD);
        }
        sb.append("/");
        //经度
        double longitudeD = Double.valueOf(df.format(Double.valueOf(longitude)));
        if (longitudeD > 0) {
            sb.append("+").append(longitudeD);
        } else {
            sb.append(longitudeD);
        }

        extField.put("deviceLocation", sb.toString());
        return JSONObject.toJSONString(extField);
    }

    /**
     * 处理二维码交易结果
     */
    public void dealPayResult(QrCodeTransNotice transNotice) {
        try {
            EnjoyPayQrCodeConfig qrCodeConfig = configs.getQrCodeConfig();
            if (StringUtil.isNullOrEmpty(cacheService.get(transNotice.getQrNo())) || EnjoyPayConstant.REDIS_KEY.equals(cacheService.get(transNotice.getQrNo()))) {
                cacheService.set(transNotice.getQrNo(), JSONObject.toJSONString(transNotice), qrCodeConfig.getQrCodeInfoInvalidTime(), TimeUnit.SECONDS);
            }
            QrcodePayTransLog transLog = new QrcodePayTransLog();
            transLog.setMessageCode(transNotice.getQrNo());
            transLog.setTradeSeqNo(transNotice.getTradeSeqNo());
            transLog.setTradeContent(JSONObject.toJSONString(transNotice));
            transLog.setUid(ParameterThreadLocal.getUid());
            transLog.setCreatedAt(new Date());
            transLog.setUpdatedAt(new Date());
            transLogMapper.insertSelective(transLog);
        } catch (Exception e) {
            log.warn("处理二维码交易结果 交易流水号:" + transNotice.getTradeSeqNo(), e);
        }
    }

    /**
     * 处理二维码交易密码通知结果
     */
    public void dealPwdDisPlayResult(QrCodePwdNotice pwdNotice) {
        try {
            EnjoyPayQrCodePwdConfig qrCodePwdConfig = configs.getEnjoyPayTradePassWordDisplayConfig();
            cacheService.set("PWD-" + pwdNotice.getQrNo(), JSONObject.toJSONString(pwdNotice), qrCodePwdConfig.getQrCodePwdInvalidTime(), TimeUnit.SECONDS);
            QrcodePwdDisplayLog displayLog = new QrcodePwdDisplayLog();
            displayLog.setUid(pwdNotice.getUid());
            displayLog.setQrNo(pwdNotice.getQrNo());
            displayLog.setTradeSeqNo("PWD-" + pwdNotice.getTradeSeqNo());
            displayLog.setNeedPassword(pwdNotice.getNeedPassword());
            displayLog.setCreatedAt(new Date());
            displayLog.setUpdatedAt(new Date());
            pwdDisplayLogMapper.insertSelective(displayLog);
        } catch (Exception e) {
            log.warn("处理二维码交易密码通知结果异常-交易流水号:" + pwdNotice.getTradeSeqNo(), e);
        }
    }

    /**
     * 获取二维码支付交易结果
     */
    public QrCodeTradeResultResp queryQrCodePayResult(String qrNos) {
        if (StringUtil.isNullOrEmpty(qrNos)) {
            return null;
        }
        List<String> qrNoList = Arrays.asList(qrNos.split(","));
        Collections.sort(qrNoList, Collections.reverseOrder());
        for (String qrNo : qrNoList) {
            QrCodeTradeResultResp tradeResultResp = QrCodeTradeResultResp.builder().build();
            EnjoyPayQrCodeConfig qrCodeConfig = configs.getQrCodeConfig();
            try {
                //从redis中获取
                String qrPayResult = cacheService.get(qrNo);
                if (StringUtil.isNotEmpty(qrPayResult)) {
                    if (EnjoyPayConstant.REDIS_KEY.equals(qrPayResult)) {
                        //continue，直到全部都没查到 return
                        continue;
                    } else {
                        //从redis中获取到了信息，return
                        return buildQrCodeTradeResultResp(tradeResultResp, qrPayResult, qrCodeConfig);
                    }
                }
                //从数据库中获取
                QrcodePayTransLogExample example = new QrcodePayTransLogExample();
                example.createCriteria().andMessageCodeEqualTo(qrNo);
                example.setOrderByClause("created_at asc");
                List<QrcodePayTransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(example);
                if (!CollectionUtils.isEmpty(transLogs)) {
                    //放缓存
                    cacheService.set(transLogs.get(0).getMessageCode(), transLogs.get(0).getTradeContent(), qrCodeConfig.getQrCodeInfoInvalidTime(), TimeUnit.SECONDS);
                    return buildQrCodeTradeResultResp(tradeResultResp, transLogs.get(0).getTradeContent(), qrCodeConfig);
                } else {
                    //第一次查 数据库也没查到,给redis赋值，避免之后继续与数据库交互
                    cacheService.set(qrNo, EnjoyPayConstant.REDIS_KEY, qrCodeConfig.getQrCodeInfoInvalidTime(), TimeUnit.SECONDS);
                    //continue，直到全部都没查到 return
                    continue;
                }
            } catch (Exception e) {
                return QrCodeTradeResultResp.builder()
                        .tradeFailInfo(QrCodeTradeResultResp.TradeFailInfo.builder()
                                .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder()
                                        .text(EnjoyPayConstant.I_KNOW).build())
                                .message(qrCodeConfig.getServerErrorContent())
                                .build())
                        .resultStatus(true)
                        .tradeStatus(false)
                        .build();
            }
        }
        return QrCodeTradeResultResp.builder().resultStatus(false).tradeStatus(false).build();
    }

    /**
     * 获取二维码支付交易结果
     */
    public QrCodeTradeResultResp queryQrCodePayResultForPost(FetchQRCodeResultReq req) {
        String qrNos = req.getQrNos();
        if (StringUtil.isNullOrEmpty(qrNos)) {
            return null;
        }
        List<String> qrNoList = Arrays.asList(qrNos.split(","));
        Collections.sort(qrNoList, Collections.reverseOrder());
        for (String qrNo : qrNoList) {
            QrCodeTradeResultResp tradeResultResp = QrCodeTradeResultResp.builder().build();
            EnjoyPayQrCodeConfig qrCodeConfig = configs.getQrCodeConfig();
            try {
                //从redis中获取
                String qrPayResult = cacheService.get(qrNo);
                if (StringUtil.isNotEmpty(qrPayResult)) {
                    if (EnjoyPayConstant.REDIS_KEY.equals(qrPayResult)) {
                        //continue，直到全部都没查到 return
                        continue;
                    } else {
                        //从redis中获取到了信息，return
                        return buildQrCodeTradeResultResp(tradeResultResp, qrPayResult, qrCodeConfig);
                    }
                }
                //从数据库中获取
                QrcodePayTransLogExample example = new QrcodePayTransLogExample();
                example.createCriteria().andMessageCodeEqualTo(qrNo);
                example.setOrderByClause("created_at asc");
                List<QrcodePayTransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(example);
                if (!CollectionUtils.isEmpty(transLogs)) {
                    //放缓存
                    cacheService.set(transLogs.get(0).getMessageCode(), transLogs.get(0).getTradeContent(), qrCodeConfig.getQrCodeInfoInvalidTime(), TimeUnit.SECONDS);
                    return buildQrCodeTradeResultResp(tradeResultResp, transLogs.get(0).getTradeContent(), qrCodeConfig);
                } else {
                    //第一次查 数据库也没查到,给redis赋值，避免之后继续与数据库交互
                    cacheService.set(qrNo, EnjoyPayConstant.REDIS_KEY, qrCodeConfig.getQrCodeInfoInvalidTime(), TimeUnit.SECONDS);
                    //continue，直到全部都没查到 return
                    continue;
                }
            } catch (Exception e) {
                return QrCodeTradeResultResp.builder()
                        .tradeFailInfo(QrCodeTradeResultResp.TradeFailInfo.builder()
                                .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder()
                                        .text(EnjoyPayConstant.I_KNOW).build())
                                .message(qrCodeConfig.getServerErrorContent())
                                .build())
                        .resultStatus(true)
                        .tradeStatus(false)
                        .build();
            }
        }
        return QrCodeTradeResultResp.builder().resultStatus(false).tradeStatus(false).build();
    }

    /**
     * 获取二维码交易密码通知结果
     */
    public QrCodePwdInfoResp queryQrCodePwdDisPlay(String qrNos) {
        if (StringUtil.isNullOrEmpty(qrNos)) {
            return null;
        }
        EnjoyPayQrCodePwdConfig qrCodePwdConfig = configs.getEnjoyPayTradePassWordDisplayConfig();
        List<String> qrNoList = Arrays.asList(qrNos.split(","));
        Collections.sort(qrNoList, Collections.reverseOrder());
        for (String qrNo : qrNoList) {
            try {
                //从redis中获取
                String qrCodePwdResult = cacheService.get("PWD-" + qrNo);
                if (StringUtil.isNotEmpty(qrCodePwdResult)) {
                    if (EnjoyPayConstant.REDIS_PWD_KEY.equals(qrCodePwdResult)) {
                        //continue，直到全部都没查到 return
                        continue;
                    } else {
                        //从redis中获取到了信息，return
                        QrCodePwdNotice qrCodePwdNotice = JSONObject.parseObject(qrCodePwdResult, QrCodePwdNotice.class);
                        return QrCodePwdInfoResp.builder()
                                .needPwdDisPlay(qrCodePwdNotice.getNeedPassword())
                                .qrNo(qrCodePwdNotice.getQrNo())
                                .tradeSeqNo(qrCodePwdNotice.getTradeSeqNo()).build();
                    }
                }
                //从数据库中获取
                QrcodePwdDisplayLogExample displayLogExample = new QrcodePwdDisplayLogExample();
                displayLogExample.createCriteria().andQrNoEqualTo(qrNo);
                List<QrcodePwdDisplayLog> displayLogList = pwdDisplayLogMapper.selectByExample(displayLogExample);
                if (!CollectionUtils.isEmpty(displayLogList)) {
                    //放缓存
                    cacheService.set("PWD-" + displayLogList.get(0).getQrNo(), String.valueOf(displayLogList.get(0).getNeedPassword()), qrCodePwdConfig.getQrCodePwdInvalidTime(), TimeUnit.SECONDS);
                    return QrCodePwdInfoResp.builder()
                            .needPwdDisPlay(displayLogList.get(0).getNeedPassword())
                            .qrNo(displayLogList.get(0).getQrNo())
                            .tradeSeqNo(displayLogList.get(0).getTradeSeqNo()).build();
                } else {
                    //第一次查 数据库也没查到,给redis赋值，避免之后继续与数据库交互
                    cacheService.set("PWD-" + qrNo, EnjoyPayConstant.REDIS_PWD_KEY, qrCodePwdConfig.getQrCodePwdInvalidTime(), TimeUnit.SECONDS);
                    //continue，直到全部都没查到 return
                    continue;
                }

            } catch (Exception e) {
                return QrCodePwdInfoResp.builder().needPwdDisPlay(false).build();
            }
        }
        return QrCodePwdInfoResp.builder().needPwdDisPlay(false).build();
    }

    /**
     * 获取二维码交易密码通知结果
     */
    public QrCodePwdInfoResp queryQrCodePwdDisPlayForPost(FetchQRCodeResultReq req) {
        String qrNos = req.getQrNos();
        if (StringUtil.isNullOrEmpty(qrNos)) {
            return null;
        }
        EnjoyPayQrCodePwdConfig qrCodePwdConfig = configs.getEnjoyPayTradePassWordDisplayConfig();
        List<String> qrNoList = Arrays.asList(qrNos.split(","));
        Collections.sort(qrNoList, Collections.reverseOrder());
        for (String qrNo : qrNoList) {
            try {
                //从redis中获取
                String qrCodePwdResult = cacheService.get("PWD-" + qrNo);
                if (StringUtil.isNotEmpty(qrCodePwdResult)) {
                    if (EnjoyPayConstant.REDIS_PWD_KEY.equals(qrCodePwdResult)) {
                        //continue，直到全部都没查到 return
                        continue;
                    } else {
                        //从redis中获取到了信息，return
                        QrCodePwdNotice qrCodePwdNotice = JSONObject.parseObject(qrCodePwdResult, QrCodePwdNotice.class);
                        return QrCodePwdInfoResp.builder()
                                .needPwdDisPlay(qrCodePwdNotice.getNeedPassword())
                                .qrNo(qrCodePwdNotice.getQrNo())
                                .tradeSeqNo(qrCodePwdNotice.getTradeSeqNo()).build();
                    }
                }
                //从数据库中获取
                QrcodePwdDisplayLogExample displayLogExample = new QrcodePwdDisplayLogExample();
                displayLogExample.createCriteria().andQrNoEqualTo(qrNo);
                List<QrcodePwdDisplayLog> displayLogList = pwdDisplayLogMapper.selectByExample(displayLogExample);
                if (!CollectionUtils.isEmpty(displayLogList)) {
                    //放缓存
                    cacheService.set("PWD-" + displayLogList.get(0).getQrNo(), String.valueOf(displayLogList.get(0).getNeedPassword()), qrCodePwdConfig.getQrCodePwdInvalidTime(), TimeUnit.SECONDS);
                    return QrCodePwdInfoResp.builder()
                            .needPwdDisPlay(displayLogList.get(0).getNeedPassword())
                            .qrNo(displayLogList.get(0).getQrNo())
                            .tradeSeqNo(displayLogList.get(0).getTradeSeqNo()).build();
                } else {
                    //第一次查 数据库也没查到,给redis赋值，避免之后继续与数据库交互
                    cacheService.set("PWD-" + qrNo, EnjoyPayConstant.REDIS_PWD_KEY, qrCodePwdConfig.getQrCodePwdInvalidTime(), TimeUnit.SECONDS);
                    //continue，直到全部都没查到 return
                    continue;
                }

            } catch (Exception e) {
                return QrCodePwdInfoResp.builder().needPwdDisPlay(false).build();
            }
        }
        return QrCodePwdInfoResp.builder().needPwdDisPlay(false).build();
    }

    /**
     * 校验幂等
     */
    public boolean checkIdempotent(String lockKey) {
        QrcodePayTransLogExample transLogExample = new QrcodePayTransLogExample();
        transLogExample.createCriteria().andTradeSeqNoEqualTo(lockKey);
        int resultCount = transLogMapper.countByExample(transLogExample);
        if (resultCount > 0) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * 校验幂等-交易密码展示
     */
    public boolean checkIdempotentForPwd(String lockKey) {
        QrcodePwdDisplayLogExample displayLogExample = new QrcodePwdDisplayLogExample();
        displayLogExample.createCriteria().andTradeSeqNoEqualTo(lockKey);
        int resultCount = pwdDisplayLogMapper.countByExample(displayLogExample);
        if (resultCount > 0) {
            return false;
        } else {
            return true;
        }
    }

    public QrCodeTradeResultResp buildQrCodeTradeResultResp(QrCodeTradeResultResp tradeResultResp, String qrPayResult, EnjoyPayQrCodeConfig qrCodeConfig) {
        QrCodeTransNotice transNotice = JSONObject.parseObject(qrPayResult, QrCodeTransNotice.class);
        log.debug("transNotice结果集:{}", JSON.toJSONString(transNotice));
        QrCodeTradeResultResp.TradeSuccessInfo tradeSuccessInfo = QrCodeTradeResultResp.TradeSuccessInfo.builder().build();
        QrCodeTradeResultResp.TradeFailInfo tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder().build();
        boolean payStatus = false;
        if (ResultStatusEnum.SUCCESS.equals(transNotice.getResultStatusEnum())) {
            String subTitle = null;
            String tradeAmount = null;
            payStatus = true;
            List<QrCodeTradeResultResp.TradeSuccessInfo.TradeItem> tradeItemList = Lists.newArrayList();
            for (EnjoyPaySuccessTradeItemEnum itemEnum : EnjoyPaySuccessTradeItemEnum.values()) {
                QrCodeTradeResultResp.TradeSuccessInfo.TradeItem item = QrCodeTradeResultResp.TradeSuccessInfo.TradeItem.builder().build();
                switch (itemEnum) {
                    case TRADE_AMOUNT:
                        item.setKey(itemEnum.getDescription());
                        item.setValue("¥" + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getTxnAmt())));
                        tradeItemList.add(item);
                        break;
                    case COUPON_AMOUNT:
                        //优惠样式
                        if (Objects.nonNull(transNotice) && null != transNotice.getPracticalAmount()) {
                            item.setKey(itemEnum.getDescription());
                            item.setValue("<font color='F9752B'>" + "-¥" + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getCouponAmount())) + "</font>");//立减金额
                            tradeItemList.add(item);
                            CouponAmountStyleBo couponAmountBo = configs.getCouponAmountStyleSwitch();
                            log.debug("couponAmountBo标签值:{}", JSON.toJSONString(couponAmountBo));
                            if(Objects.isNull(couponAmountBo)){
                                subTitle = TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getTxnAmt()));//显示原消费金额
                                tradeAmount = TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getPracticalAmount()));//副标题显示优惠后消费金额
                            }else{
                                subTitle = String.format(couponAmountBo.getSubTitle(),TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getTxnAmt())));//显示原消费金额
                                tradeAmount = couponAmountBo.getTradeAmount() + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getPracticalAmount()));//副标题显示优惠后消费金额
                            }
                            /*subTitle = "<strike>" + "¥" + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getTxnAmt())) + "</strike>";//显示原消费金额
                            tradeAmount = "<font size='16'>¥</font>" + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getPracticalAmount()));//副标题显示优惠后消费金额*/
                            log.debug("闪付消费成功界面,subTitle:{},tradeAmountP{}",subTitle,tradeAmount);
                        }
                        break;
                    case MERCHANT_NAME:
                        item.setKey(itemEnum.getDescription());
                        item.setValue(transNotice.getMerchantName());
                        tradeItemList.add(item);
                        break;
                    case TRADE_TIME:
                        item.setKey(itemEnum.getDescription());
                        item.setValue(DateUtil.convert2Str(transNotice.getTransTime(), DateUtil.NYRSFM));
                        tradeItemList.add(item);
                        break;
                    case TRADE_SEQ_NO:
                        item.setKey(itemEnum.getDescription());
                        item.setValue(transNotice.getTradeSeqNo());
                        tradeItemList.add(item);
                        break;
                    case VOUCHER_NUM:
                        item.setKey(itemEnum.getDescription());
                        item.setValue(transNotice.getVoucherNum());
                        tradeItemList.add(item);
                        break;
                    default:
                        //do nothing
                        break;
                }
            }
            tradeSuccessInfo
                    = QrCodeTradeResultResp.TradeSuccessInfo.builder()
                    .title(qrCodeConfig.getSuccessTitle())
                    .subTitle(qrCodeConfig.getSubSuccessTitle())
                    .tradeAmount("<font size='16'>¥</font>" + TradeUtils.decimalFormatFromFen(Integer.parseInt(transNotice.getTxnAmt())))
                    .tradeItems(tradeItemList)
                    .build();
            if (StringUtil.isNotEmpty(subTitle) && StringUtil.isNotEmpty(tradeAmount)) {
                tradeSuccessInfo.setSubTitle(subTitle);
                tradeSuccessInfo.setTradeAmount(tradeAmount);
            }

        } else if (ResultStatusEnum.FAILURE.equals(transNotice.getResultStatusEnum())) {
            List<GetLimitResp> limits = creditAccountFeignClient.listLimits(ParameterThreadLocal.getUid(), Lists.newArrayList("ENJOY_PAY"), false);
            if (CollectionUtils.isEmpty(limits)) {//确保异常情况
                tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder()
                        .negativeInfo(QrCodeTradeResultResp.TradeFailInfo.NegativeInfo.builder().text(EnjoyPayConstant.CANCEL).build())
                        .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder().text(EnjoyPayConstant.REPAY).build())
                        .message(qrCodeConfig.getCommonErrorContent())
                        .title(qrCodeConfig.getErrorTitle()).build();
            } else {
                Integer txnAmt = Integer.valueOf(transNotice.getTxnAmt() == null ? "0" : transNotice.getTxnAmt());
                Integer creditLimit = limits.get(0).getLimit();
                Integer availableLimit = limits.get(0).getAvailableLimit();
                if (MsgConstant.DENSITY_FREE_ERROR.equals(transNotice.getRetCode())) {
                    tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder()
                            .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder().text(EnjoyPayConstant.I_KNOW).build())
                            .message(MsgConstant.DENSITY_FREE_ERROR_MSG)
                            .title(qrCodeConfig.getErrorTitle()).build();
                } else if (MsgConstant.DENSITY_PWD_TIME_OUT.equals(transNotice.getRetCode())) {//密码输入超时
                    tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder()
                            .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder().text(EnjoyPayConstant.I_KNOW).build())
                            .message(MsgConstant.DENSITY_PWD_TIME_OUT_MSG)
                            .title(qrCodeConfig.getErrorTitle()).build();
                } else if (MsgConstant.QR_AMOUNT_LIMIT_ERROR.equals(transNotice.getRetCode())) {
                    tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder()
                            .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder().text(EnjoyPayConstant.I_KNOW).build())
                            .message(MsgConstant.TO_QR_AMOUNT_LIMIT)
                            .title(qrCodeConfig.getErrorTitle()).build();
                } else if (creditLimit >= txnAmt && availableLimit < txnAmt) { //1.额度已被占用导致还享花可用额度不足(授信额度>支付金额)
                    EnjoyPayQrCodeConfig.ElasticFrame config = qrCodeConfig.getAvailableLimitNotEnoughConfig();
                    config.getRightButtonConfig().setUrl(buildBillJumpUrl());
                    tradeFailInfo = buildTradeFailInfo(config);
                } else if (creditLimit > 0 && creditLimit < txnAmt) { //2.支付金额超出用户现有还享花额度（授信额度>0,且授信额度<支付金额）
                    tradeFailInfo = buildTradeFailInfo(qrCodeConfig.getLimitNotEnoughConfig());
                } else if (creditLimit <= 0) { //3.用户资质变差导致还享花额度关为0（授信额度<=0）
                    EnjoyPayQrCodeConfig.ElasticFrame config = qrCodeConfig.getNotLimitConfig();
                    config.setRightButtonConfig(null);
                    tradeFailInfo = buildTradeFailInfo(config);
                } else {
                    tradeFailInfo = QrCodeTradeResultResp.TradeFailInfo.builder()
                            .negativeInfo(QrCodeTradeResultResp.TradeFailInfo.NegativeInfo.builder().text(EnjoyPayConstant.CANCEL).build())
                            .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder().text(EnjoyPayConstant.REPAY).build())
                            .message(qrCodeConfig.getCommonErrorContent())
                            .title(qrCodeConfig.getErrorTitle()).build();
                }
            }
        }
        tradeResultResp.setTradeFailInfo(tradeFailInfo);
        tradeResultResp.setTradeSuccessInfo(tradeSuccessInfo);
        tradeResultResp.setTradeStatus(payStatus);
        tradeResultResp.setResultStatus(true);
        return tradeResultResp;
    }

    public QuickAction getQuickAction(String uid) {
        Map<String, String> homePageConfigs = configs.getEnjoyPayAppHomePageConfig();
        QuickAction quickAction = QuickAction.builder().build();
        //判断有无还享花额度
        AccountResp account = accountService.getAccountLimit(uid, cn.caijiajia.loanutil.enums.BusinessTypeEnum.ENJOY_PAY.name());
        if (null != account) {
            //二维码是否要引导开户
            AccountQueryReq queryReq = new AccountQueryReq();
            queryReq.setUid(uid);
            queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
//                AccountQueryResp accountResp = debitAccountEngineRpc.query(queryReq);
            AccountQueryResp accountResp = debitAccountEngineFeignClient.query(queryReq);
            quickAction.setStatus(accountResp.getOpenStatus().name());

            if (AppVersionConfig.supported(AppVersionEnum.BXBANK_POPDIALOG, configs)) {
                Map<String, QuickAction.PopDialog> bxBankPopupWindowConfig = configs.getBxBankNotOpenAccountConfig();
                if (OpenAccountStatus.NONE.name().equals(quickAction.getStatus())) {
                    quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.NONE.name()));
                }
                if (OpenAccountStatus.FAILURE.name().equals(quickAction.getStatus())) {
                    quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.FAILURE.name()));
                }
                if (OpenAccountStatus.PROCESSING.name().equals(quickAction.getStatus())) {
                    quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.PROCESSING.name()));
                }
                if (OpenAccountStatus.SUCCESS.name().equals(quickAction.getStatus())) {
                    QuickAction.PopDialog popDialog = bxBankPopupWindowConfig.get(OpenAccountStatus.SUCCESS.name());
                    quickAction.setJumpUrl(popDialog.getPositiveInfo().getUrl());
                }
                quickAction.setTrackName("付款码");
                return quickAction;
            }

            quickAction.setJumpUrl(homePageConfigs.get("haveAccountJumpUrl") + accountResp.getOpenStatus().name());
            quickAction.setTrackName("付款码");
        } else {
            quickAction.setJumpUrl(homePageConfigs.get("noAccountJumpUrl"));
        }

        return quickAction;
    }

    public QrCodeTradeResultResp.TradeFailInfo buildTradeFailInfo(EnjoyPayQrCodeConfig.ElasticFrame config) {
        if (null == config.getRightButtonConfig()) {
            return QrCodeTradeResultResp.TradeFailInfo.builder()
                    .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder()
                            .text(config.getLeftButtonConfig().getText())
                            .url(config.getLeftButtonConfig().getUrl()).build())
                    .message(config.getMessage())
                    .title(config.getTitle()).build();
        }
        return QrCodeTradeResultResp.TradeFailInfo.builder()
                .negativeInfo(QrCodeTradeResultResp.TradeFailInfo.NegativeInfo.builder()
                        .text(config.getLeftButtonConfig().getText())
                        .url(config.getLeftButtonConfig().getUrl()).build())
                .positiveInfo(QrCodeTradeResultResp.TradeFailInfo.PositiveInfo.builder()
                        .text(config.getRightButtonConfig().getText())
                        .url(config.getRightButtonConfig().getUrl()).build())
                .message(config.getMessage())
                .title(config.getTitle()).build();
    }

    public String buildBillJumpUrl() {
        String url = "";
        //获取账单状态
        BillSummaryReq billSummaryReq = new BillSummaryReq(ParameterThreadLocal.getUid());
        BillSummaryResp billSummaryResp = loanFeignClient.summary(billSummaryReq);
        BillSummaryResp.RepayInfo repayInfo = billSummaryResp.getRepayInfo();
        if (null != repayInfo) {
            if (AmountTypeEnum.LEFT_AMOUNT.equals(repayInfo.getAmountType())) {
                url = "huanbei://enjoyPayBill?billTypeEnum=REPAY";
            } else if (AmountTypeEnum.EXCEED.equals(repayInfo.getAmountType())) {
                url = "huanbei://enjoyPayBill?billTypeEnum=HISTORY";
            } else if (AmountTypeEnum.NOT_OUT_ACCOUNT.equals(repayInfo.getAmountType())) {
                url = "huanbei://enjoyPayBill?billTypeEnum=TO_REPAY";
            }
        } else {
            url = "huanbei://enjoyPayBill";
        }
        return url;
    }

    public void queryQrCodePwdVoucher(QrcodePwdVoucherReq req) {
        //调用校验凭证是否正确
        VerifyOtpReq otpReq = new VerifyOtpReq();
        otpReq.setOtp(req.getVoucher());
        otpReq.setUid(ParameterThreadLocal.getUid());
        otpReq.setScene(SceneEnum.USAGE_DEAL_PASSWORD);
        otpReq.setSubScene(UsageSubScene.ENJOY_PAY);
        VerifyOtpResult result = userauthFeignClient.verifyOtp(otpReq);
        if (!result.isSuccess()) {
            //校验未通过
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_QRCODE_PAY_CHECK_ERROR_CODE,
                    ErrorResponseConstants.ENJOY_PAY_QRCODE_PAY_CHECK_ERROR_MSG);
        }
        //通知中台交易
        QrCodeConfirmPwdReq pwdReq = new QrCodeConfirmPwdReq();
        pwdReq.setUid(ParameterThreadLocal.getUid());
        pwdReq.setIsCorrect(result.isSuccess());
        pwdReq.setQrNo(req.getQrNo());
        pwdReq.setTradeSeqNo(req.getTradeSeqNo());
        qrCodeFeignClient.noticeQrCodePwd(pwdReq);
    }
}
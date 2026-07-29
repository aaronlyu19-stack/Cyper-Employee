package cn.caijiajia.fundcore.service.certdeal.pull;

import cn.caijiajia.filegw.common.req.HistoryDaysTransferReq;
import cn.caijiajia.filegw.common.vo.DateNode;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.bo.cert.HistoryCertExcBo;
import cn.caijiajia.fundcore.bo.cert.TransferCertReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.feign.filegw.FilegwFeignClient;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.CertDealFactory;
import cn.caijiajia.fundcore.service.certdeal.CertDealService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class CertPullService {


    @Autowired
    private Configs configs;

    @Autowired
    private FilegwFeignClient filegwFeignClient;
    @Autowired
    private CertDealFactory certDealFactory;

    /**
     * 根据指定日期，调用文件网关进行转存
     * @param transferFileReq
     */
    /**
     * 根据业务日期传输证书
     *
     * @param transferFileReq 传输证书的请求对象，包含银行代码、业务日期和证书类型等信息
     */
    public void transferCertByBizDate(TransferCertReq transferFileReq) {
        // 文件转存流程参数
        String excBank = transferFileReq.getBank();
        // 检查是否配置了历史证书开始时间
        if (!configs.getHistoryCertStartTimes().containsKey(excBank)) {
            log.warn("CertPullService,未配置相关网关参数:{}", JSONObject.toJSONString(transferFileReq));
            return;
        }
        // 获取历史证书交换配置
        HistoryCertExcBo historyCertExcBo = configs.getHistoryCertStartTimes().get(excBank);
        // 将业务日期字符串转换为Date对象
        Date bizDate = DateUtils.stringToDate(transferFileReq.getBizDate(), DateStyle.YYYYMMDD);
        // 创建历史天数传输请求对象
        HistoryDaysTransferReq historyDaysTransferReq = new HistoryDaysTransferReq();
        // 初始化需要补传的日期范围列表
        List<DateNode> dateNodeList = Lists.newArrayList();
        dateNodeList.add(DateNode.builder().begin(bizDate).end(DateUtils.addDay(bizDate, 1)).build());
        historyDaysTransferReq.setHistoryDayRanges(dateNodeList);

        // 根据证书类型设置接口ID和触发器ID
        if (transferFileReq.getCertType().equals(CertTypeEnum.LOAN.name()) && StringUtils.isNotBlank(historyCertExcBo.getLoanInterfaceId())) {
            historyDaysTransferReq.setInterfaceId(historyCertExcBo.getLoanInterfaceId());
        }
        if (transferFileReq.getCertType().equals(CertTypeEnum.COMPENSATION.name()) && StringUtils.isNotBlank(historyCertExcBo.getCompensationInterfaceId())) {
            historyDaysTransferReq.setInterfaceId(historyCertExcBo.getCompensationInterfaceId());
        }
        if (transferFileReq.getCertType().equals(CertTypeEnum.SETTLE.name()) && StringUtils.isNotBlank(historyCertExcBo.getSettleInterfaceId())) {
            historyDaysTransferReq.setInterfaceId(historyCertExcBo.getSettleInterfaceId());
        }

        // 判断是否剔除掉幂等校验
        if ("1".equals(transferFileReq.getDirectMatch())) {
            historyDaysTransferReq.setNeedCheckIdempotentNo(false);
        }

        // 如果未设置接口ID，则记录警告并返回
        if (historyDaysTransferReq.getInterfaceId() == null) {
            log.warn("CertPullService,未配置相关网关参数:{}", JSONObject.toJSONString(historyCertExcBo));
            return;
        }
        try {
            // 调用文件网关客户端进行历史天数证书传输
            filegwFeignClient.historyDaysTransfer(historyDaysTransferReq);
        } catch (Exception e) {
            log.warn("CertPullService,调用网关异常:{}", JSONObject.toJSONString(historyCertExcBo), e);
        }
    }

    /**
     * 根据指定日期，开始将资方上传凭证文件记录到凭证表中
     *
     * @param transferFileReq
     */
    public void handFile2Cert(TransferCertReq transferFileReq) {
        try {
            // 获取资方信息
            String bank = transferFileReq.getBank();
            // 根据资方获取对应的凭证外部数据配置
            CertExternalData certExternalData = configs.getCertExternalDataMap().get(bank);
            // 检查凭证配置是否有效，如果无效则记录警告并返回
            if (certExternalData == null || CollectionUtils.isEmpty(certExternalData.getTypes()) || !certExternalData.getTypes().contains(transferFileReq.getCertType())) {
                log.warn("CertPullService,未发现相关凭证配置,{}", JSONObject.toJSONString(transferFileReq));
                return;
            }
            // 更新凭证外部数据的凭证类型和目标日期
            certExternalData.setTypes(Arrays.asList(transferFileReq.getCertType()));
            certExternalData.setTargetDay(DateUtils.stringToDate(transferFileReq.getBizDate(), DateStyle.YYYYMMDD));
            // 根据资方获取对应的凭证处理服务
            CertDealService certDealService = certDealFactory.getHandlerService(bank);
            // 调用凭证处理服务的文件转存
            certDealService.transferFile(certExternalData);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}

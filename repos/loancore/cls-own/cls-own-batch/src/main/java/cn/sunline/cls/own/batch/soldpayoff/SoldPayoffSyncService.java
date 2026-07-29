package cn.sunline.cls.own.batch.soldpayoff;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.service.file.OssFileService;
import cn.sunline.cls.base.service.file.bo.OssFileReadBO;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.soldpayoff.bo.SoldPayoffLoanBO;
import cn.sunline.cls.own.batch.soldpayoff.bo.SoldPayoffLoanBO.SoldPayoffTermBO;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSON;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.util.DateUtils.YYYY_MM_DD_HH_MM_SS;

/**
 * <pre>
 * 出让后结清同步服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/13
 */
@Service
public class SoldPayoffSyncService {

    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 订单号
     */
    private static final String FILED_ORDER_NO = "order_no";
    /**
     * 结清时间
     */
    private static final String FILED_SOLD_PAYOFF_TIME = "sold_payoff_time";

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private OssFileService ossFileService;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsTermTag rClsTermTag;
    @Autowired
    private EventProducer eventProducer;
    @Value("${event_sold_payoff}")
    private String eventSoldPayoff;
    @Autowired
    private LoanCutMsgManager  loanCutMsgManager;

    private QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
    private QClsLoan qClsLoan = QClsLoan.clsLoan;
    private QClsTerm qClsTerm = QClsTerm.clsTerm;


    /**
     * 出让后结清处理
     *
     * @param externalData job参数
     */
    public void soldPayoff(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            logger.warn("SoldPayoffSync ignore By externalData empty");
            return;
        }
        // 读取oss数据并处理
        final OssFileReadBO ossFileRead = JSON.parseObject(externalData, OssFileReadBO.class);
        ossFileService.handle(ossFileRead, dataLineMap -> {
            final String billNo = dataLineMap.get(FILED_ORDER_NO);
            final String soldPayoffTime = dataLineMap.get(FILED_SOLD_PAYOFF_TIME);
            this.handleDate(billNo, soldPayoffTime);
        });
    }

    /**
     * 结清后出让打标
     *
     * @param billNo         订单号
     * @param soldPayoffTime 结清时间
     */
    private void handleDate(String billNo, String soldPayoffTime) {
        logger.info("SoldPayoffSync start {}", billNo);
        try {
            ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo)).fetchOne();
            final List<ClsTerm> clsTermList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo)).fetch();
            if (clsLoan == null || CollectionUtils.isEmpty(clsTermList)) {
                logger.warn("SoldPayoffSync ignore By term not exist: {}", billNo);
            }
            List<ClsTermTag> clsTermTagList = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(qClsTermTag.billNo.eq(billNo)).fetch();
            if (CollectionUtils.isEmpty(clsTermTagList)) {
                logger.warn("SoldPayoffSync ignore By term not sold: {}", billNo);
            }
            final List<ClsTermTag> clsTermTagSoldList = clsTermTagList.stream().filter(tag -> TagType.SOLD.name().equals(tag.getHandleTagType())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(clsTermTagSoldList)) {
                logger.warn("SoldPayoffSync ignore By term not sold: {}", billNo);
            }
            // 解析结清时间
            Date soldPayoffDate = null;
            if (StringUtils.isNotEmpty(soldPayoffTime)) {
                soldPayoffDate = DateUtils.parse(soldPayoffTime, YYYY_MM_DD_HH_MM_SS);
            }

            // 更新分期标签
            for (ClsTermTag clsTermTag : clsTermTagSoldList) {
                clsTermTag.setSoldPayoff(Indicator.Y.name());
                clsTermTag.setSoldPayoffTime(soldPayoffDate);
            }
            baseTxService.accept(clsTermTagSoldList, rClsTermTag::saveAll);

            // 上报订单出让后结清事件
            this.sendEvent(clsLoan, clsTermList, clsTermTagSoldList);
            // 发送出让后结清消息
            loanCutMsgManager.sendLoanChangeMsgPayOff(soldPayoffDate,clsLoan);
        } catch (Exception e) {
            logger.error(String.format("SoldPayoffSync error : %s", billNo), e);
        }
    }

    /**
     * 上报订单出让后结清事件
     *
     * @param clsLoan            订单
     * @param clsTermList        分期列表
     * @param clsTermTagSoldList 出让后分期标签列表
     */
    private void sendEvent(ClsLoan clsLoan, List<ClsTerm> clsTermList, List<ClsTermTag> clsTermTagSoldList) {
        try {
            final SoldPayoffLoanBO soldPayoffLoanBO = this.convertSoldPayoffLoan(clsLoan, clsTermList, clsTermTagSoldList);
            eventProducer.send(eventSoldPayoff, System.currentTimeMillis(), soldPayoffLoanBO.getUid(), soldPayoffLoanBO);
        } catch (Exception e) {
            final String billNo = clsLoan.getBillNo();
            logger.error(String.format("SoldPayoffSync sendEvent error : %s", billNo), e);
        }
    }

    /**
     * 转换出让后结清订单信息
     *
     * @param clsLoan            订单
     * @param clsTermList        分期列表
     * @param clsTermTagSoldList 出让后分期标签列表
     * @return SoldPayoffLoanBO
     */
    private SoldPayoffLoanBO convertSoldPayoffLoan(ClsLoan clsLoan, List<ClsTerm> clsTermList, List<ClsTermTag> clsTermTagSoldList) {
        final SoldPayoffLoanBO soldPayoffLoan = new SoldPayoffLoanBO();
        soldPayoffLoan.setUid(clsLoan.getUid());
        soldPayoffLoan.setBillNo(clsLoan.getBillNo());
        soldPayoffLoan.setChannel(clsLoan.getChannel());
        soldPayoffLoan.setBank(clsLoan.getChannel());
        soldPayoffLoan.setAssetId(clsLoan.getAssetId());
        soldPayoffLoan.setLoanStatus(clsLoan.getLoanStatus().name());
        soldPayoffLoan.setBusinessType(clsLoan.getBusinessType());
        soldPayoffLoan.setTermList(this.convertSoldPayoffTerm(clsTermList, clsTermTagSoldList));
        return soldPayoffLoan;
    }


    /**
     * 转换出让后结清分期信息
     *
     * @param clsTermList        分期列表
     * @param clsTermTagSoldList 出让后分期标签列表
     * @return List<SoldPayoffTermBO>
     */
    private List<SoldPayoffTermBO> convertSoldPayoffTerm(List<ClsTerm> clsTermList, List<ClsTermTag> clsTermTagSoldList) {
        final Map<String, ClsTerm> termMap = ClsCollectionUtil.toMap(clsTermList, ClsTerm::getTermId, Function.identity());
        return clsTermTagSoldList.stream()
                .map(clsTermTag -> {
                    final ClsTerm clsTerm = termMap.get(clsTermTag.getTermId());
                    final SoldPayoffTermBO soldPayoffTerm = new SoldPayoffTermBO();
                    soldPayoffTerm.setTermNo(clsTerm.getTermNo());
                    soldPayoffTerm.setTermStatus(clsTerm.getTermStatus().name());
                    soldPayoffTerm.setSold(Indicator.Y.name());
                    soldPayoffTerm.setSoldTime(DateUtils.format(clsTermTag.getHandleTagTime(), YYYY_MM_DD_HH_MM_SS));
                    soldPayoffTerm.setSoldPayOff(clsTermTag.getSoldPayoff());
                    soldPayoffTerm.setSoldPayOffTime(DateUtils.format(clsTermTag.getSoldPayoffTime(), YYYY_MM_DD_HH_MM_SS));
                    return soldPayoffTerm;
                }).collect(Collectors.toList());
    }

}

package cn.sunline.cls.own.batch.tools;

import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.event.EventManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.own.batch.daily.s7000.CutMessageItem;
import cn.sunline.cls.own.batch.daily.s7000.MessageItem;
import cn.sunline.cls.param.enums.EventCode;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/01/25 21:52
 */
@Service
public class CutMessageTestProcessService {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @PersistenceContext(unitName = "default")
    protected EntityManager em;

    QClsLoan qClsLoan = QClsLoan.clsLoan;


    @Autowired
    private MessageCommonUtil messageCommonUtil;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;

    @Autowired
    private LoanCutMsgManager loanCutMsgManager;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EventManager eventManager;

    @Transactional
    public void process(List<String> uids) {
        TransactionStatus transaction = platformTransactionManager.getTransaction(new DefaultTransactionDefinition());
        try {
            List< MessageItem>  messageItems = new ArrayList<>();
            for (String uid : uids){
                messageItems.add(loadItemByKey(uid));
            }
            write(messageItems);
            em.flush();
            platformTransactionManager.commit(transaction);
        }catch (Exception ex){
            logger.error("Start process daily6000 {} {} error.", ex);
            platformTransactionManager.rollback(transaction);
        }
    }

    public void write(List<? extends MessageItem> items) throws Exception {
        for (MessageItem item : items) {
            long startTime = System.currentTimeMillis();
            List<CutMessageItem> cutMessageItems = item.getCutMessageItem();
            for (CutMessageItem cutMessage : cutMessageItems) {
                try {
                    sendMsg(cutMessage);
                } catch (Exception e) {
                    logger.error("日终进行消息处理异常, uid[{}]", cutMessage.getUid());
                    throw e;
                }
            }
            long endPort1 = System.currentTimeMillis();
            List<CutMessageItem> apiCutMessageItems = item.getApiCutMessageItem();
            for (CutMessageItem cutMessage : apiCutMessageItems) {
                try {
                    if (org.apache.commons.lang3.StringUtils.isNotBlank(cutMessage.getMaxExceedStatus())
                            && !"M0".equals(cutMessage.getMaxExceedStatus())
                    ) {
                        sendApiMsg(cutMessage);
                    }
                } catch (Exception e) {
                    logger.error("日终进行api消息处理异常, uid[{}]", cutMessage.getUid());
                    throw e;
                }
            }
            long endPort2 = System.currentTimeMillis();
            if(endPort2-startTime >=loanCoreAppConfig.getCutMsgCostTime()){
                logger.info("R7500 sendMsg time,{},{}", endPort1-startTime,endPort2-startTime);
            }

        }
    }
    protected MessageItem loadItemByKey(String key) {
        long startTime = System.currentTimeMillis();
        MessageItem item = new MessageItem();
        List<Tuple> tuples = new JPAQueryFactory(em)
                .select(qClsLoan.uid, qClsLoan.businessType,qClsLoan.channel,qClsLoan.overDueStage,qClsLoan.overdueDays).from(qClsLoan)
                .where(qClsLoan.uid.eq(key)).fetch();
        List<ClsLoan> clsLoans = loanCutMsgManager.convertClsLoan(tuples);

        // ~ 更新账户逾期状态
        List<Account> accounts = accountService.updateAccountOverDueStatus(key, null, clsLoans, false);
        List<Account> apiAccounts = accountService.updateApiAccountOverDueStatus(key, clsLoans, false);
        // ~ 切换根据account生成
        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
        if(Objects.nonNull(createAccountConfig) && createAccountConfig.isSendMessageFlag()){
            item.setCutMessageItem(convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,accounts)));
            item.setApiCutMessageItem(convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,apiAccounts)));
            return item;
        }

        long endPort1 = System.currentTimeMillis();
        List<CutMessageItem> cutMessageItem = convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,null, clsLoans));
        item.setCutMessageItem(cutMessageItem);
        long endPort2 = System.currentTimeMillis();
        List<CutMessageItem> apiCutMessageItem = convertCutMessageItem(loanCutMsgManager.buildCutMessageItemForApi(key,clsLoans));
        item.setApiCutMessageItem(apiCutMessageItem);
        long endPort3 = System.currentTimeMillis();
        if(endPort3-startTime >=loanCoreAppConfig.getCutMsgCostTime()){
            logger.info("R7500 exec time,{},{},{},uid={}", endPort1-startTime,endPort2-startTime,endPort3-startTime,key);
        }
        return item;
    }

    protected void sendMsg(CutMessageItem cutMessage) {
        logger.debug("日终进行消息处理, uid[{}]", cutMessage.getUid());
        CutMessageItem cutMessageItem = new CutMessageItem();
        cutMessageItem.setUid(cutMessage.getUid());
        cutMessageItem.setBusinessType(cutMessage.getBusinessType());
        cutMessageItem.setMaxExceedStatus(cutMessage.getMaxExceedStatus());
        cutMessageItem.setMaxExceedDays(cutMessage.getMaxExceedDays());
        // JSONObject messageBody = new JSONObject(messageJsonMap);
        messageCommonUtil.generateMessageRec(cutMessage.getUid(),JSON.toJSONString(cutMessageItem),MessageExcnangeConstant.LOAN_EXCHANGE_USEREXCEED, null);
        eventManager.eventProduce(EventCode.LOAN_USER_EXCEED.getCode(), cutMessageItem.getUid(), cutMessageItem);
    }

    protected void sendApiMsg(CutMessageItem cutMessage) {
        logger.debug("日终进行消息处理, uid[{}]", cutMessage.getUid());
        CutMessageItem cutMessageItem = new CutMessageItem();
        cutMessageItem.setUid(cutMessage.getUid());
        cutMessageItem.setBusinessType(cutMessage.getBusinessType());
        cutMessageItem.setMaxExceedStatus(cutMessage.getMaxExceedStatus());
        cutMessageItem.setChannel(cutMessage.getChannel());
        cutMessageItem.setMaxExceedDays(cutMessage.getMaxExceedDays());
        // JSONObject messageBody = new JSONObject(messageJsonMap);
        messageCommonUtil.generateMessageRec(cutMessage.getUid(),JSON.toJSONString(cutMessageItem),MessageExcnangeConstant.LOANCORE_EXCHANGE_CHANNELUSEREXCEED, null);
    }

    private List<cn.sunline.cls.own.batch.daily.s7000.CutMessageItem> convertCutMessageItem(List<cn.sunline.cls.base.facility.message.CutMessageItem>  CutMessageItems){
        if(CollectionUtils.isEmpty(CutMessageItems)){
            return new ArrayList<>();
        }
        return CutMessageItems.stream().map(item -> {
            cn.sunline.cls.own.batch.daily.s7000.CutMessageItem cutMessageItem= new cn.sunline.cls.own.batch.daily.s7000.CutMessageItem();
            cutMessageItem.setUid(item.getUid());
            cutMessageItem.setMaxExceedStatus(item.getMaxExceedStatus());
            cutMessageItem.setChannel(item.getChannel());
            cutMessageItem.setBusinessType(item.getBusinessType());
            cutMessageItem.setMaxExceedDays(item.getMaxExceedDays());
            return cutMessageItem;
        }).collect(Collectors.toList());

    }

}
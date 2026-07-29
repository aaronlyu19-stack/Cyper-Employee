package cn.caijiajia.fundcore.util;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 序列号生成工具类
 *
 * @Author wangjingyuan
 * @Date 2019-04-15 17:00
 * @Version 1.0
 **/
@Slf4j
@Component
public class SequenceUtil {

    private static final String DATE_PATTERN = "yyyyMMdd";
    private static final String DATA_KEY = "date";
    private static final String SERIAL_KEY = "value";
    private static final String CREDIT_SEQ_NO = "credit_seq_no";
    private static final String CREDIT_QUERY_SEQ_NO = "credit_query_seq_no";
    private static final String LEND_TRIAL_SEQ_NO = "lend_trial_seq_no";
    public static final String LEND_SEQ_NO = "lend_seq_no";
    public static final String BIND_CARD_SEQ_NO = "bind_card_seq_no";
    public static final String REPAY_TRIAL_SEQ_NO = "repay_trial_seq_no";
    public static final String REPAY_SEQ_NO = "repay_seq_no";
    public static final String REGISTER_SEQ_NO = "register_seq_no";
    public static final String UNITE_RISK_CONTROL_SEQ_NO = "unite_risk_control_seq_no";
    public static final String FILE_TRANSFER_SEQ_NO = "file_transfer_seq_no";
    public static final String LEND_QUERY_SEQ_NO = "lend_query_seq_no";
    public static final String REPAY_PLAN_NO = "repay_plan_seq_no";
    public static final String BUY_BACK_NO = "buy_back_seq_no";
    public static final String PROMOTE_LIMIT_NO = "promote_limit_no";
    public static final String FACE_DETECT_NO = "face_detect_no";
    public static final String ID_CARD_CHANGE_NOTIFY_NO = "id_card_change_notify_no";
    public static final String SETTLE_CERT_APPLY_NO = "settle_cert_apply_no";
    public static final String COMPENSATORY_NOTIFY_NO = "compensatory_notify_no";
    @Autowired
    private SequenceClient sequenceClient;
    @Autowired
    private Configs configs;

    /**
     * 统一的序列号生成工具
     *
     * @param bank
     * @param bizType
     * @return
     */
    public String getSeqNo(String bank, BizSupportEnum bizType) {
        Map<String, Map<String, SeqGenerateRule>> rules = configs.getFundcoreSeqGenerateRule();
        SeqGenerateRule rule = rules.get(bizType.name()).get(bank);
        if (rule == null) {
            return null;
        }
        String seqNo;
        switch (bizType) {
            case LEND_TRIAL:
                seqNo = LEND_TRIAL_SEQ_NO;
                break;
            case FILE_TRANSFER:
                seqNo = FILE_TRANSFER_SEQ_NO;
                break;
            case TRY_BIND_CARD:
                seqNo = BIND_CARD_SEQ_NO;
                break;
            case REGISTER:
                seqNo = REGISTER_SEQ_NO;
                break;
            case LEND:
                seqNo = LEND_SEQ_NO;
                break;
            case LEND_QUERY:
                seqNo = LEND_QUERY_SEQ_NO;
                break;
            case CREDIT:
                seqNo = CREDIT_SEQ_NO;
                break;
            case CREDIT_QUERY:
                seqNo = CREDIT_QUERY_SEQ_NO;
                break;
            case REPAY_TRIAL:
                seqNo = REPAY_TRIAL_SEQ_NO;
                break;
            case REPAY:
                seqNo = REPAY_SEQ_NO;
                break;
            case REPAY_PLAN:
                seqNo = REPAY_PLAN_NO;
                break;
            case UNITE_RISK_CONTROL:
                seqNo = UNITE_RISK_CONTROL_SEQ_NO;
                break;
            case CREDIT_PORTRAIT:
                seqNo = CREDIT_SEQ_NO;
                break;
            case BUY_BACK:
                seqNo = BUY_BACK_NO;
                break;
            case PROMOTE_LIMIT:
                seqNo = PROMOTE_LIMIT_NO;
                break;
            case FACE_DETECT:
                seqNo = FACE_DETECT_NO;
                break;
            case ID_CARD_CHANGE_NOTIFY:
                seqNo = ID_CARD_CHANGE_NOTIFY_NO;
                break;
            case SETTLE_CERT_APPLY:
                seqNo = SETTLE_CERT_APPLY_NO;
                break;
            case COMPENSATORY_NOTIFY:
                seqNo = COMPENSATORY_NOTIFY_NO;
                break;
            default:
                throw new CjjServerException(ErrorResponse.NO_SUPPORT_CODE, ErrorResponse.NOT_SUPPORTED_MSG);
        }
        JSONObject sequence = new JSONObject(sequenceClient.getBatchSeqNum(seqNo));
        String dateStr = new DateTime(sequence.getDate(DATA_KEY)).toString(rule.getDateStyle());
        Integer value = sequence.getInteger(SERIAL_KEY);
        int suffixLength = rule.getLength() - rule.getPrefix().length() - rule.getDateStyle().length();
        if (!Strings.isNullOrEmpty(rule.getDifFlag())) {
            suffixLength = suffixLength - rule.getDifFlag().length();
        }
        if (suffixLength <= 0) {
            log.warn("{}的{}序列号规则配置有误", bank, bizType);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.SYSTEM_ERROR_MSG);
        }

        String seqFormat = new StringBuilder().append(rule.getPrefix()).append("%s")
                // 新增拼接内容
                .append(Strings.isNullOrEmpty(rule.getDifFlag()) ? "" : rule.getDifFlag())
                .append("%0").append(suffixLength).append("d").toString();
        return String.format(seqFormat, dateStr, value);
    }


    public String getSeqNo(BizSupportEnum bizSupportEnum) {
        return getSeqNo(DbKeyThreadlocalStore.getBankThreadLocal(), bizSupportEnum);
    }

    /**
     * 单纯获取seqNo
     *
     * @return
     */
    public String getSequenceValue() {
        JSONObject sequence = new JSONObject(sequenceClient.getBatchSeqNum(LEND_SEQ_NO));
        String dateStr = new DateTime(sequence.getDate(DATA_KEY)).toString(DateStyle.YYYYMMDD.getValue());
        Integer value = sequence.getInteger(SERIAL_KEY);
        return String.format("%s%010d", dateStr, value);
    }

    /**
     * 获取的序列号长度补6位
     *
     * @return
     */
    public String getSequenceValue6L() {
        JSONObject sequence = new JSONObject(sequenceClient.getBatchSeqNum(LEND_SEQ_NO));
//        String dateStr = new DateTime(sequence.getDate(DATA_KEY)).toString(DateStyle.YYYYMMDD.getValue());
        Integer value = sequence.getInteger(SERIAL_KEY);
        return String.format("%010d",value);
    }
}

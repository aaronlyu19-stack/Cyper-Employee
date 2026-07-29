/*
  Caijiajia confidential
  <p>
  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
  <p>
  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.common.constant.inner.error;

/**
 * @author gogogo
 */
public class ErrorResponseConstants {

    public static final Integer DUPLICATE_REQUEST_CODE = 8301;
    public static final String DUPLICATE_REQUEST_MESSAGE = "重复交易，请查询原交易结果";

    public static final Integer SYSTEM_ERROR_CODE = 8302;
    public static final String SYSTEM_ERROR_MESSAGE = "系统异常";

    public static final Integer PROCESSING_CODE = 8303;
    public static final String PROCESSING_MESSAGE = "交易处理中，请稍后查询交易结果";
    public static final String PROCESSING_MESSAGE_FOR_REROUTING = "重选路由交易处理中，请稍后查询交易结果";

    public static final Integer TRANS_FAILED_CODE = 8304;
    public static final String TRANS_FAILED_MESSAGE = "三方系统交易失败";
    public static final String ALLINPAY_USER_PAY_SIGN_ERROR = "签约失败，交易终止";

    public static final Integer SUBMITTED_CODE = 8305;
    public static final String SUBMITTED_MESSAGE = "交易已提交，系统马上进行处理，请稍后";

    public static final int CARD_NO_INVALID_CODE = 8305;
    public static final String CARD_NO_INVALID_MESSAGE = "不支持该银行卡，请更换一张";
    public static final String DEBIT_CARD_NO_INVALID_MESSAGE = "不支持该银行卡，请更换一张";

    public static final int VALIDATION_ERROR_CODE = 8306;
    public static final String VALIDATION_MOBILE_EMPTY_MESSAGE = "储蓄卡需要提供手机号";

    public static final int VALIDATION_CARDINFO_ERROR_CODE = 8307;
    public static final String VALIDATION_CARDINFO_ERROR_MESSAGE = "卡信息不存在";

    /**
     * 此code有特殊含义，慎用，在欧拉计划中oracle系统会根据此code判断是否招行掉单，如果是掉单会进行人工重试
     */
    public static final int CMBC_TRANS_NOT_FOUND_CODE = 8308;
    public static final String CMBC_TRANS_NOT_FOUND_MESSAGE = "返回值缺少参数";

    public static final int INVALID_TRANS_SERIAL_CODE = 8311;
    public static final String INVALID_TRANS_SERIAL_MESSAGE = "交易流水号不存在";

    public static final int MUL_UNKNOWN_TRANS_LOG_DATA_CODE = 8312;
    public static final String MUL_UNKNOWN_TRANS_LOG_DATA_MESSAGE = "同流水同渠道存在多条UNKNOWN交易记录";

    public static final int NO_TRANS_RECORD_CODE = 8315;
    public static final String NO_TRANS_RECORD_MSG = "未查询到交易记录";

    public static final Integer APP_PAY_BIZ_SERIAL_ERROR_CODE = 8320;
    public static final String APP_PAY_BIZ_SERIAL_ERROR_MSG = "未找到成功的原交易订单，App支付退款无法进行";

    public static final int OVER_PER_DAY_LIMIT_CODE = 8939;
    public static final String OVER_PER_DAY_LIMIT_MSG = "超过每人每日限额";

    public static final int OVER_DAY_LIMIT_CODE = 8940;
    public static final String OVER_DAY_LIMIT_MSG = "超过总计每日限额";

    public static final int OVER_PER_DAY_TIME_LIMIT_CODE = 8941;
    public static final String OVER_PER_DAY_TIME_LIMIT_MSG = "超过每人每日限次数";

    public static final int OVER_SINGLE_AMT_LIMIT_CODE = 8942;
    public static final String OVER_SINGLE_AMT_LIMIT_MSG = "超过单笔金额限制";

    public static final String VERIFY_SIGN_ERR_MSG = "验证签名错误";
    public static final int VERIFY_SIGN_ERR_CODE = 18000;

    public static final Integer NO_VALIDATION_MOBILE_ERROR_CODE = 8500;
    public static final String NO_VALIDATION_MOBILE_ERROR_MGS = "无验证开卡手机号";

    public static final int BIZTYPE_ERROR_CODE = 8501;
    public static final String BIZTYPE_ERROR_MESSAGE = "无效的BIZTYPE";

    public static final int NO_CHANNEL = 8502;
    public static final String NO_CHANNEL_MESSAGE = "交易失败，由于无可用的还款渠道";

    public static final int VALIDATION_NO_CHANNEL = 8503;
    public static final String VALIDATION_NO_CHANNEL_MESSAGE = "无可用的验卡渠道，请更换一张卡";

    public static final int ASYNC_USERPAY_CODE = 8504;
    public static final String ASYNC_USERPAY_MESSAGE = "异步还款请求接收成功";

    public static final int ASYNC_USERPAY_WAIT_CODE = 8506;
    public static final String ASYNC_USERPAY_WAIT_MESSAGE = "异步交易执行中，请等待";

    public static final int USERPAY_TIMEOUT_CODE = 8507;
    public static final String USERPAY_TIMEOUT_MESSAGE = "交易超时，直接置为失败";
    public static final String TRADE_TIMEOUT_MESSAGE = "交易超时，直接置为失败";

    public static final int SIGNCONTRACT_TIMEOUT_CODE = 8508;
    public static final String SIGNCONTRACT_TIMEOUT_MESSAGE = "签约超时，直接置为失败";

    public static final int BUILD_SIGN_ERROR_CODE = 9402;
    public static final String BUILD_SIGN_ERROR_MSG = "build sign error,please check";

    public static final int CREATE_UNIFIED_ORDER_ERROR_CODE = 9403;
    public static final String CREATE_UNIFIED_ORDER_ERROR_MSG = "微信创建统一订单失败";

    public static final int WECHAT_REFUND_ERROR_CODE = 9407;
    public static final String WECHAT_REFUND_ERROR_MSG = "微信退款申请失败。";

    public static final int WECHAT_REFUND_QUERY_ERROR_CODE = 9408;
    public static final String WECHAT_REFUND_QUERY_ERROR_MSG = "微信退款结果查询失败。";

    public static final int WECHAT_ORDER_QUERY_ERROR_CODE = 9409;
    public static final String WECHAT_ORDER_QUERY_ERROR_MSG = "微信查询订单结果失败";

    public static final int WECHAT_ORDER_QUERY_NET_ERROR_CODE = 9410;
    public static final String WECHAT_ORDER_QUERY_NET_ERROR_MSG = "微信查询订单通讯失败";

    public static final int PAYMENT_NOT_FOUND_CODE = 8601;
    public static final String PAYMENT_NOT_FOUND_MESSAGE = "未查询到订单";

    public static final int BAOFOO_SYNC_SHARE_BILL_STATUS_JOB_ERROR_CODE = 8602;
    public static final String BAOFOO_SYNC_SHARE_BILL_STATUS_JOB_ERROR_MSG = "宝付同步分账订单状态超时";

    public static final int VALIDATION_EXCEED_LIMIT_CODE = 8603;
    public static final String VALIDATION_EXCEED_LIMIT_CREDIT_MESSAGE = "您的信用卡认证失败次数过多，请更换卡片或明天再试";
    public static final String VALIDATION_EXCEED_LIMIT_DEBIT_MESSAGE = "您的储蓄卡认证失败次数过多，请更换卡片或明天再试";
    public static final String VALIDATION_EXCEED_LIMIT_MESSAGE = "您的银行卡认证失败次数过多，请更换卡片或明天再试";

    public static final int ALLINPAY_USERPAY_QUERY_ERROR_CODE = 8605;
    public static final String ALLINPAY_USERPAY_QUERY_MSG = "代扣查询异常";

    public static final int ALLIN_CONFIG_ERROR_CODE = 11001;
    public static final String ALLIN_CONFIG_ERROR_MSG = "通联基本配置项找不到";

    public static final int ALLIN_CERTIFICATION_ERROR_CODE = 11002;
    public static final String ALLIN_CERTIFICATION_ERROR_MSG = "通联验卡失败";

    public static final int FUIOU_CONFIG_ERROR_CODE = 11003;
    public static final String FUIOU_CONFIG_ERROR_MSG = "富友基本配置项找不到";

    public static final int JOB_INTERRUPTED_CODE = 11008;
    public static final String JOB_INTERRUPTED_MESSAGE = "线程中断";

    public static final int WE_CHAT_REFUND_REPEATE_ERROR_CODE = 11009;
    public static final String WE_CHAT_REFUND_REPEATE_ERROR_MSG = "微信退款记录重复退款异常";

    public static final int BF_CONTRACT_PAY_NO_ERROR_CODE = 11010;
    public static final String BF_CONTRACT_PAY_NO_ERROR_MSG = "宝付协议支付协议号错误";

    public static final int ALLIN_CONTRACT_QUERY_ERROR_CODE = 11011;
    public static final String ALLIN_CONTRACT_QUERY_ERROR_MSG = "通联协议号查询失败";

    public static final int ALLIN_CONTRACT_PAY_NO_ERROR_CODE = 11012;
    public static final String ALLIN_CONTRACT_PAY_NO_ERROR_MSG = "通联协议支付协议号错误";

    public static final int VALID_CARD_UID_ILLEGAL_CODE = 11013;
    public static final String VALID_CARD_UID_ILLEGAL_MSG = "不支持该UID的验卡";

    public static final int UID_NOTMATCH_BIZ_CODE_CODE = 11014;
    public static final String UID_NOTMATCH_BIZ_CODE_MSG = "用户UID和业务码不匹配";

    public static final int FUIOU_CERTIFICATION_ERROR_CODE = 20002;
    public static final String FUIOU_CERTIFICATION_ERROR_MSG = "富友验卡失败";

    public static final String BAIFUBAO_QUERY_ERROR_MESSAGE = "百度支付查询异常";
    public static final int BAIDU_CONFIG_ERROR_CODE = 11010;
    public static final String BAIDU_CONFIG_ERROR_MSG = "百度支付基本配置项找不到";

    public static final String VALIDATION_ERROR_MSG = "验卡异常,请稍后重试";

    public static final String WE_CHAT_TRANSFER_ERROR = "微信企业付款异常,请稍后重试";

    public static final int WE_CHAT_BIZ_SERIAL_EMPTY_CODE = 20003;
    public static final String WE_CHAT_BIZ_SERIAL_EMPTY_MSG = "微信业务流水号为空";

    public static final int UPLOAD_FAILED_EMPTY_FILE_CODE = 20005;
    public static final String UPLOAD_FAILED_EMPTY_FILE_MSG = "上传失败，文件无效";

    public static final int UPLOAD_FAILED_EMPTY_FOLDER_CODE = 20006;
    public static final String UPLOAD_FAILED_EMPTY_FOLDER_MSG = "上传失败，上传路径无效";

    public static final int BIZ_CODE_CONFIG_SAVE_CODE = 20007;
    public static final String BIZ_CODE_CONFIG_SAVE_MSG = "bizCode保存失败";

    public static final int BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR = 20008;
    public static final String BIZ_CODE_CONFIG_SPLIT_CHECK_MSG = "bizCode分账校验失败";

    public static final int MERCHANTID_SAVE_ERROR = 20008;
    public static final String MERCHANTID_SAVE_MSG = "商户号保存失败";

    public static final int SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE = 20009;
    public static final String SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG = "存在多个相关资方类，请确认是否有效";

    public static final int SYSTEM_ERROR_SERVICE_NOT_IMPL_CODE = 20010;
    public static final String SYSTEM_ERROR_SERVICE_NOT_IMPL_MSG = "未实现相关的资方类";

    public static final int LIANLIAN_CONTRACT_PAY_NO_ERROR_CODE = 20015;
    public static final String LIANLIAN_CONTRACT_PAY_NO_ERROR_MSG = "连连协议支付协议号错误";

    public static final int PAYMENT_TRANS_DATA_DOUBLE_WRITE_ERROR_CODE = 20016;
    public static final String PAYMENT_TRANS_DATA_DOUBLE_WRITE_ERROR_MSG = "协议签约订单表迁移数据双写失败";

    public static final int PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_CODE = 20017;
    public static final String PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_MSG = "类型转换错误，ValidationResultEnum To TransResultStatus error";

    public static final int PAYMENT_KMS_CERTIFICATE_FILE_NOT_EXIST_ERROR_CODE = 40001;
    public static final String PAYMENT_KMS_CERTIFICATE_FILE_NOT_EXIST_ERROR_MSG = "kms凭证文件下载错误";

    public static final int PAYMENT_KMS_CREDENTIALS_NOT_EXIST_ERROR_CODE = 40002;
    public static final String PAYMENT_KMS_CREDENTIALS_NOT_EXIST_ERROR_MSG = "kms凭证获取错误";

    public static final int PAYMENT_KMS_FIELD_NAME_CONVERT_CREDENTIALS_ERROR_CODE = 40003;
    public static final String PAYMENT_KMS_FIELD_NAME_CONVERT_CREDENTIALS_ERROR_MSG = "fieldName转换成kms证书编码错误";

    public static final int PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE = 40004;
    public static final String PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG = "bizSerial对应多条订单表记录，数据错误";

    public static final int PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE = 40005;
    public static final String PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG = "merchSerial对应多条订单表记录，数据错误";

    public static final int PAYMENT_APP_PARAM_CHECK_ERROR_CODE = 40006;
    public static final String PAYMENT_APP_PARAM_CHECK_ERROR_MSG = "获取现在支付 及 微信参数异常";

    public static final int PAYMENT_BUILD_APP_PARAM_ERROR_CODE = 40007;
    public static final String PAYMENT_BUILD_APP_PARAM_ERROR_MSG = "构建APP参数异常";

    public static final int USER_PAY_CHANNEL_ROUTER_BIZFLOW_ERROR_CODE = 40008;
    public static final String USER_PAY_CHANNEL_ROUTER_BIZFLOW_ERROR_MESSAGE = "代收渠道路由流程执行异常";

    private ErrorResponseConstants() {
    }
}

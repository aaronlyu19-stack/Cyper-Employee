-- ============================================================================
-- 兜底扣原因明细表 — 改造版（v2.0）
-- 原始: 林秀红 2023-12-21 | 改造: 2026-06-29
-- 变更: 1.PAYMENT归因16场景全覆盖 2.DOCKING失败8大类REGEXP自动分类
-- ============================================================================

-- 建表（新增8列，共45列）
CREATE TABLE IF NOT EXISTS ${pdm_acctops}.pdm_acctops_doudi_deduction_reason_detail_df (
      stg_ord_no STRING COMMENT '订单号'
    , stg_pla_no STRING COMMENT '计划分期号'
    , ast_id STRING COMMENT '资金包'
    , fud STRING COMMENT '资金方'
    , stg_no INT COMMENT '期数'
    , rep_mod STRING COMMENT '资金账还款模式（ONLINE,OFFLINE）'
    , adjust_id STRING COMMENT '扣款流水号（客账）'
    , pay_channel STRING COMMENT '扣款支付渠道'
    , trans_date DATE COMMENT '交易日期'
    , term_repay_amt decimal(26 ,10) COMMENT '交易本金'
    , repayment_bill_no_connect STRING COMMENT 'IE关联还款单编号'
    , repayment_bill_no STRING COMMENT 'IE还款单编号'
    , deduct_bill_no  STRING COMMENT '扣款单编号,唯一'
    , uid STRING COMMENT 'uid'
    , biz_serial STRING COMMENT '策略业务流水号'
    , running_status  STRING COMMENT '策略运行状态:BLANK-空跑、EXECUTE-正式执行、GRAY-灰度'
    , documents STRING COMMENT '说明'
    , isInDarkTime STRING COMMENT '是否黑暗期'
    , isOverdueLimitTime STRING COMMENT '是否达到切扣时间'
    , isAllAmountRepay STRING COMMENT '是否全额还款'
    , repayWay STRING COMMENT '还款方式'
    , isOverdueLimitDays STRING COMMENT '是否达到切扣天数'
    , isDownByPlanComponents STRING COMMENT '是否调账1'
    , isDownByPlanAllComponents STRING COMMENT '是否调账2'
    , orderNo STRING COMMENT '订单2'
    , principalRepayChannel STRING COMMENT '本金扣款渠道'
    , assetRepayChannel STRING COMMENT '资金包还款通道'
    -- ==== 新增 8 列 ====
    , isAssetPayOff STRING COMMENT '是否对资结清'
    , includeOrderNum STRING COMMENT '包含订单数量'
    , isProjectEnd STRING COMMENT '项目是否已结束'
    , isIncludeOverPay STRING COMMENT '是否包含溢缴款及优惠券支付方式'
    , deductFlag STRING COMMENT '扣款标识'
    , fundTag STRING COMMENT '订单HOLD标识'
    , isCardFund STRING COMMENT '扣款卡是否未与资金方签约'
    , payType STRING COMMENT '支付方式'
    -- ==== 以下原有 ====
    , reason STRING COMMENT '原因'
    , reason1 STRING COMMENT '原因1'
    , message_1 STRING COMMENT '信息'
    , reason_final STRING COMMENT '原因分类'
    , reason_detail STRING COMMENT '原因明细'
)
COMMENT '兜底扣原因明细表'
PARTITIONED BY (
    ds STRING
);


-- ============================================================================
-- 写入数据
-- ============================================================================

-- IE（扣款）和策略匹配
with t1 as (
    select deduct_bill_no, uid
         , case when biz_serial is not null then repayment_bill_no
                WHEN biz_serial is null then repay_apply_no
           end as repayment_bill_no_connect
         , repayment_bill_no
    from (
        select repayment_bill_no
             , repay_apply_no
             , deduct_bill_no, uid
        from ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
        where ds = '${bizdate}'
        group by repayment_bill_no
               , repay_apply_no
               , deduct_bill_no
               , uid
    ) a
    left join (
        select biz_serial
        from ods_pdw_loan.ods_pdw_loan_log_sparklinglogic_product_op_orc_di
        where ds >= '20260601'
          and ds <= '${bizdate}'
          and ruLe_key = 'JC-202405140002'
    ) b
    on a.repayment_bill_no = b.biz_serial
)

-- 去除冲销的订单分期
, t2 as (
    select adjust_id, bill_no, term_id, pay_channel, trans_date, term_repay_amt
    from (
        select deduct_serial as adjust_id
             , stage_order_no as bill_no
             , stage_plan_no as term_id
             , deduct_channel as pay_channel
             , date(trade_at) as trans_date
             , sum(amount/100.00) as term_repay_amt
        from ods_pdw_loan.ods_pdw_loan_dsaccountingcoreali_accounting_accounting_trade_di
        where ds >= '20260601'
          and trade_code = 9010
          and balance_component = 'PRINCIPAL'
        group by deduct_serial, stage_order_no, stage_plan_no, deduct_channel, date(trade_at)
    ) a
    left join (
        select deduct_serial, stage_order_no, stage_plan_no, deduct_channel
        from ods_pdw_loan.ods_pdw_loan_dsaccountingcoreali_accounting_accounting_trade_di
        where ds >= '20260601'
          and trade_code = 9011
          and balance_component = 'PRINCIPAL'
        group by deduct_serial, stage_order_no, stage_plan_no, deduct_channel
    ) b on a.adjust_id = b.deduct_serial
    where b.deduct_serial is null
)

-- 资金组还款大宽表
, t3 as (
SELECT stg_ord_no
    , stg_pla_no
    , ast_id
    , fud
    , stg_no
    , rep_mod
    , adjust_id
    , pay_channel
    , trans_date
    , term_repay_amt
    , repayment_bill_no_connect
    , repayment_bill_no
    , deduct_bill_no
    , uid
    , biz_serial
    , running_status
    , documents
    , isInDarkTime
    , isOverdueLimitTime
    , isAllAmountRepay
    , repayWay
    , isOverdueLimitDays
    , isDownByPlanComponents
    , isDownByPlanAllComponents
    , orderNo
    , principalRepayChannel
    , assetRepayChannel
    -- ==== 新增 8 列透传 ====
    , isAssetPayOff
    , includeOrderNum
    , isProjectEnd
    , isIncludeOverPay
    , deductFlag
    , fundTag
    , isCardFund
    , payType
FROM (
    select stg_ord_no
         , stg_pla_no
         , ast_id
         , fud
         , stg_no
         , rep_mod
    from dbus.dbus_repay_plan_process_nrt_hvy
    where ds = '${bizdate}'
      and act_lab = 'benefit'
      and fud_sta = 3
      and rep_mod is not null
) a
left join (
    select adjust_id, term_id, bill_no, pay_channel, trans_date, term_repay_amt
    from t2
) b on a.stg_pla_no = b.term_id
left join (
    select repayment_bill_no_connect, repayment_bill_no, deduct_bill_no, uid
    from t1
    group by repayment_bill_no, deduct_bill_no, uid, repayment_bill_no_connect
) c on b.adjust_id = c.deduct_bill_no
LEFT OUTER JOIN (
    SELECT biz_serial
         , running_status
         , SUBSTR(documents, 2, LENGTH(documents) - 2) AS documents
         -- ==== 原有字段 ====
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isInDarkTime')            AS isInDarkTime
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isOverdueLimitTime')       AS isOverdueLimitTime
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isAllAmountRepay')         AS isAllAmountRepay
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.repayWay')                 AS repayWay
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INNER.isOverdaytime')            AS isOverdueLimitDays
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isDownByPlanComponents')   AS isDownByPlanComponents
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isDownByPlanAllComponents') AS isDownByPlanAllComponents
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.orderNo')                  AS orderNo
         , get_json_object(documents, '$[0].OUTPUT.deductBillList[0].deductChannel')                        AS principalRepayChannel
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.deductWay')                AS assetRepayChannel
         -- ==== 新增字段 ====
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isAssetPayOff')            AS isAssetPayOff
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.includeOrderNum')          AS includeOrderNum
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.projectEnd')               AS isProjectEnd
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isIncludeOverPay')         AS isIncludeOverPay
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.deductFlag')               AS deductFlag
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.fundTag')                  AS fundTag
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INNER.cardFund')                 AS isCardFund
         , get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.payType')                  AS payType
    FROM ods_pdw_loan.ods_pdw_loan_log_sparklinglogic_product_op_orc_di
    WHERE ds >= '20260601'
      AND ds <= '${bizdate}'
      AND ruLe_key = 'JC-202405140002'
    GROUP BY biz_serial, running_status, documents   -- 新增：防重跑数据重复
) d ON c.repayment_bill_no_connect = d.biz_serial
WHERE SUBSTR(bill_no, 1, 2) <> 'EP'
  and trans_date >= '2026-06-01'
  and stg_ord_no = orderNo
  and running_status = 'EXECUTE'
  and (
      -- 条件①: 用户主动还款（微信通过 payType 识别，支付宝/线下仍用 pay_channel）
      payType = 'WECHAT_PAY'
      or pay_channel in ('ALIPAY','OFFLINE_REPAY')
      -- 条件②: 兜底扣通道（扩大枚举，新增 PAYMENT/三方/四方分账）
      or (
          payType != 'WECHAT_PAY'
          and pay_channel not in ('ALIPAY','OFFLINE_REPAY')
          and assetRepayChannel in ('DOCKING','BOTH_SIDE_DEDUCT','DOCKING_SPLIT_ACCOUNT','PAYMENT','THREE_SPLIT_ACCOUNT','FOUR_SPLIT_ACCOUNT')
      )
  )
  and trans_date <= date(to_date('${bizdate}','yyyymmdd'))
)

-- 根据入参、出参做一级原因分类
, t4 as (
    select stg_ord_no
         , stg_pla_no
         , ast_id
         , fud
         , stg_no
         , rep_mod
         , adjust_id
         , pay_channel
         , trans_date
         , term_repay_amt
         , repayment_bill_no_connect
         , repayment_bill_no
         , deduct_bill_no
         , uid
         , biz_serial
         , running_status
         , documents
         , isInDarkTime
         , isOverdueLimitTime
         , isAllAmountRepay
         , repayWay
         , isOverdueLimitDays
         , isDownByPlanComponents
         , isDownByPlanAllComponents
         , orderNo
         , principalRepayChannel
         , assetRepayChannel
         -- ==== 新增 8 列透传 ====
         , isAssetPayOff
         , includeOrderNum
         , isProjectEnd
         , isIncludeOverPay
         , deductFlag
         , fundTag
         , isCardFund
         , payType
         , reason
    from (
        select stg_ord_no
             , stg_pla_no
             , ast_id
             , fud
             , stg_no
             , rep_mod
             , adjust_id
             , pay_channel
             , trans_date
             , term_repay_amt
             , repayment_bill_no_connect
             , repayment_bill_no
             , deduct_bill_no
             , uid
             , biz_serial
             , running_status
             , documents
             , isInDarkTime
             , isOverdueLimitTime
             , isAllAmountRepay
             , repayWay
             , isOverdueLimitDays
             , isDownByPlanComponents
             , isDownByPlanAllComponents
             , orderNo
             , principalRepayChannel
             , assetRepayChannel
             -- ==== 新增透传 ====
             , isAssetPayOff
             , includeOrderNum
             , isProjectEnd
             , isIncludeOverPay
             , deductFlag
             , fundTag
             , isCardFund
             , payType
             -- ==== v2.0 CASE WHEN — 16 场景全覆盖 ====
             , case
                 -- ===== 最高优先级：对资结清 =====
                 when isAssetPayOff = 'true'                                    then '对资结清后还款'
                 -- ===== 用户主动还款 =====
                 when payType = 'WECHAT_PAY'                                     then '微信还款'
                 when pay_channel in ('ALIPAY')                                  then '支付宝还款'
                 when pay_channel in ('OFFLINE_REPAY')                           then '对公线下还款'
                 -- ===== 策略关联失败 =====
                 when biz_serial is null                                         then '未关联策略交易'
                 -- ===== 阻塞条件分类 =====
                 when principalRepayChannel='PAYMENT' and isAllAmountRepay='false'
                                                                                 then '部分还款'
                 when principalRepayChannel='PAYMENT' and isOverdueLimitDays='true'
                                                                                 then '超宽限期还款'
                 when principalRepayChannel='PAYMENT' and isInDarkTime='true'
                                                                                 then '黑暗期'
                 when principalRepayChannel='PAYMENT' and repayWay='MANUAL_DEDUCT'
                                                                                 then '人工扣款'
                 when principalRepayChannel='PAYMENT'
                  and (isDownByPlanComponents='true' or isDownByPlanAllComponents='true')
                                                                                 then '账务调整'
                 when principalRepayChannel='PAYMENT' and CAST(includeOrderNum AS INT) >= 50
                                                                                 then '打包还款'
                 when principalRepayChannel='PAYMENT' and isProjectEnd='true'
                                                                                 then '项目已结束'
                 when principalRepayChannel='PAYMENT' and isIncludeOverPay='true'
                                                                                 then '包含溢缴款优惠券'
                 when principalRepayChannel='PAYMENT' and deductFlag='PAYMENT'
                                                                                 then '扣款标识为Payment'
                 when principalRepayChannel='PAYMENT' and fundTag='HOLD'
                                                                                 then 'HOLD单中还款'
                 when principalRepayChannel='PAYMENT' and isCardFund='true'
                                                                                 then '扣款卡未与资金方签约'
                 -- ===== 路由层：deductWay=PAYMENT =====
                 when principalRepayChannel='PAYMENT'
                  and assetRepayChannel in ('PAYMENT','THREE_SPLIT_ACCOUNT','FOUR_SPLIT_ACCOUNT')
                                                                                 then '资方指定代收转代付'
               end as reason
        from t3
    ) a
    inner join (
        select asset_id
             , date(cast(start_time as TIMESTAMP)) as start_time
             , date(cast(end_time as TIMESTAMP)) as end_time
        from pdw_manual.pdw_manual_asset_id_repay_type
        where repay_type in ('资金方扣款分账','两方拆扣','资金方全额扣款')
    ) b on a.ast_id = b.asset_id
       and trans_date <= end_time
       and trans_date >= start_time
)

-- 关联IE（扣款）表，二级原因分类
, t5 as (
    SELECT stg_ord_no
         , stg_pla_no
         , ast_id
         , fud
         , stg_no
         , rep_mod
         , adjust_id
         , pay_channel
         , trans_date
         , term_repay_amt
         , repayment_bill_no_connect
         , repayment_bill_no
         , deduct_bill_no
         , uid
         , biz_serial
         , running_status
         , documents
         , isInDarkTime
         , isOverdueLimitTime
         , isAllAmountRepay
         , repayWay
         , isOverdueLimitDays
         , isDownByPlanComponents
         , isDownByPlanAllComponents
         , orderNo
         , principalRepayChannel
         , assetRepayChannel
         -- ==== 新增透传 ====
         , isAssetPayOff
         , includeOrderNum
         , isProjectEnd
         , isIncludeOverPay
         , deductFlag
         , fundTag
         , isCardFund
         , payType
         , reason
         , reason1
         , repayment_bill_no_1
         -- ==== v2.0 message1：精确匹配优先 → REGEXP兜底 ====
         , case
             -- ===== 精确匹配（映射表 v2） =====
             when mapping.reason_total is not null then mapping.reason_total

             -- ===== 数据质量异常 =====
             when b.message in ('成功','访问成功','业务处理成功','无','处理中','交易成功','OK','处理成功') then '数据质量异常'
             when b.message = '' or b.message is null then '数据质量异常'

             -- ===== 1. 分账/清分异常 =====
             when b.message regexp '分账|清分|共享关系|预设分账|找不到商户' then '分账/清分异常'

             -- ===== 2. 试算失败 =====
             when b.message regexp '试算失败|试算通道为空|还款提交金额小于资方试算|调用核算系统还款试算|试算验证不通过' then '试算失败'

             -- ===== 3. 业务校验不通过 =====
             when b.message regexp '还款校验不通过|校验不通过|还款管控校验|不存在未结清账单|超24利率|超过利率红线|产品当前不允许还款|借据未逾期不适用|该订单最近没有还款|期次总金额不一致|还款金额超过盖帽金额|跨天还款|跳期还款|还款日当天不支持结清|该卡不支持当前金额的还款|到期日还款不允许|不支持逾期多期|不支持提前还款|不支持提前部分|资方试算金额|还款金额不匹配|RE传入|RE扣款|助贷模式下|参数【自主还款|债转|非默认卡|还款卡未绑定资方' then '业务校验不通过'

             -- ===== 4. 交易超限 =====
             when b.message regexp '超限|限额|超出取款|超出提款|超发卡方|限额限次|金额受限|交易额度超|超过单笔|超过银行单笔|超出银行|金额限制|限额上限|金额上限|笔数上限|笔数超|交易次数超|交易金额大于|交易金额超过银行卡单笔支付额度限制|厂商异常交易金额超过银行卡单笔支付额度限制|超过银行卡单笔交易金额限制|超过失败次数限制' then '交易超限'

             -- ===== 5. 支付协议/签约异常 =====
             when b.message regexp '协议已解|协议不存在|未与银行|未签约|未签订|无可用协议|签约协议|重新签约|解约|绑卡关系不|绑卡签约|绑定关系不|持卡人已与银行解|签约已失效|银行账户未签约|未进行签约|用户协议异常|账户未签约|快捷协议号不存在|签约信息|未找到签约|银行签约关系|银行卡未与支付|协议已撤销|协议已冻结|请重新发起签约|代收协议号|签约要素不|签约已冻结|协议未找到|协议号无效|协议不可用|未查询到签约|银行端需要重新签约|协议签约|目标方与该委托方协议|未检索到该协议|重新签约绑卡|重新绑定银行卡|协议支付|F-ZF7019|F-ZF7031|BF40008|BF00421|绑定卡.*无效|绑定卡.*注销|代收协议号.*有误' then '支付协议/签约异常'

             -- ===== 6. 渠道/银行不可用或维护 =====
             when b.message regexp '无可用渠道|无可用支付通道|未找到合适通道|无可用通道|该卡暂无可用支付通道|不支持该支付通道|渠道不支持|不支持该银行|非渠道有效交易时间|非还款时间|无可用的还款渠道|未查询到渠道|该商户无可用路由|无此交易渠道|未查得渠道组|暂无可用扣款渠道|通道不支持的银行卡|未匹配到路由|无支付渠道|产品不支持的业务类型|不支持此银行|匹配不到渠道|银行不支持该交易|维护|日切|升级暂停|系统正在升级|支付-当日失败超过上限' then '渠道/银行不可用或维护'

             -- ===== 7. 银行卡/账户异常 =====
             when b.message regexp '卡状态异常|卡号状态|冻结|挂失|黑名单|被拒绝交易|银行卡状态异常|银行卡异常|卡已注销|卡已销户|卡已过期|卡已锁定|卡未激活|账户状态异常|账户已冻结|账户已锁定|卡锁|账户状态错误|账户已过期|发卡行不允许|不允许持卡人|贷款资金不得|持卡人信息有误|卡信息或身份|信息不符|未开通快捷|未开通在线|未开通银联|暂停非柜面|账户已暂停|卡号无效|无效卡号|无效账户|卡号不存|卡种不能|受限制的卡|密码已锁定|密码输入次数|卡有风险|卡交易受限|卡交易拒绝|被锁定|身份信息验证有误|卡过期|认证信息不一致|验证失败|验证未成功|账户已注销|验证无效卡号|银行返回交易失败|付款卡状态|卡黑名单|交易被阻断|银行卡或证件|交易可能存在风险|风控限制|风控规则|风控拒绝|风控受限|风险受限|客户信息异常|该卡状态异常|该银行卡不支持|暂不支持该卡|卡暂受限|该卡未激活|该卡已冻结|该卡已锁定|该卡已关闭|姓名验证失败|四要素异常|风险控制|银行黑名单|暂停交易|止付|安全锁|卡已过有效期|账号状态不正常|卡信息校验失败|开卡注册信息不完整|卡有效期已过|银行预留信息不符|银行预留证件|持卡人账户信息有误|持卡人身份信息|开卡预留|客户基本信息不正确|持卡人身份|证件失效|个人信息|持卡人姓名|银行卡已过有效期|银行卡有效期|银行卡已关闭交易|关闭快捷支付|中止快捷|已中止快捷|绑定卡的身份识别|当前账户暂不支持该业务|当前银行卡不支持|绑定卡拒绝|证件过期|身份证过期|证件已过期|预留证件|信息发生变更|证件有效期|身份证已过期|己过期|证件到期|证件号异常或超过有效期|用户信息发生变更|信息变更|留存证件|开卡预留|证件信息|身份信息|换绑卡异常|换卡失败|请联系银行核实您的卡状态|交易受到银行风控|商户无相应交易权限|超时拒付|其他因为接收方原因|其他因接收方机构风险控制|3005:.*3999|3009:.*DK8010005' then '银行卡/账户异常'

             -- ===== 8. 系统/并发异常 =====
             when b.message regexp '系统异常|系统繁忙|系统忙|系统错误|系统开小差|无此交易|订单不存在|订单号不存在|不存在此还款|订单支付失败|订单处理超时|订单状态获取超时|请求参数错误|参数错误|签名不符|验签不通过|网关调用异常|网络异常|服务调用失败|服务故障|熔断|服务不能调用|Connection reset|Token无效|还款流水不存在|记录不存在|查无此数据|数据不存在|查无数据|找不到还款|请求数据不存在|外部系统异常|调用异常|内部错误|ESB内部错误|网关系统异常|接口内部调用|服务调用异常|注册中心中找不到|调用接口出现错误|调用子系统异常|调用账户系统异常|获取借据信息失败|调用CRM接口|产品信息查询失败|F-CLMS|查询核算|核算系统内部|Failed to invoke|IP地址不能为空|不能为空|报文数据校验失败|借据失败|网贷前置失败|线下确认异常后更正|还款超时|调用第三方异常|资方未收到请求|资方返回异常|资方扣款失败|还款记账申请失败|不允许跨分账核算单元动账|调用LAS|下游未返回报文|交易超时|请求的功能尚不支持|交易本地入库失败|外部交易流水不|流水不存在|还款处理中|支付受限|卡单置失败|系统流水号重复|该笔借据已超过当天最大|除以上原因外的请求失败默认使用此返回码|操作失败：302000|4001 找不到|银行系统异常|三方通道异常|通讯处理超时|通讯第三方系统|P端接收数据超时|ESB000000059|银联处理中心|与后台通讯异常|连接银行网络异常|还款申请请求支付系统失败|三方还款流水信息不存在|该交易流水号未查询到还款信息|交易流水号不存在|交易流水号未查询到|查无此交易|银行系统限制交易流量|银行系统处理繁忙|银行处理失败|银行系统正在日切|共享签约失败|系统调用失败|银行日终|业务不支持|未知错误码|未知异常|调用核心|待人工处理|700003|ZB000001|ZB000002|101108|E1000|业务失败:客户银行映射|银行系统限制|并发过高|并发拒绝|流量控制|请求频率过高|操作过于频繁|超出吞吐量|您的请求次数超过限制|当日失败次数过多|交易失败，请.*后重试|交易失败，请重试|支付失败.*稍后重试|还款申请.*支付系统.*失败|还款申请失败|代扣失败:请求报文|业务异常|F-ZF9997|\\[Q:ZF0000F|调用支付中心查询还款卡信息|未查询到对应的账户信息' then '系统/并发异常'

             -- ===== 兜底 =====
             else '未知原因'
           end as message1
    FROM (
        SELECT stg_ord_no
             , stg_pla_no
             , ast_id
             , fud
             , stg_no
             , rep_mod
             , adjust_id
             , pay_channel
             , trans_date
             , term_repay_amt
             , repayment_bill_no_connect
             , repayment_bill_no
             , deduct_bill_no
             , uid
             , biz_serial
             , running_status
             , documents
             , isInDarkTime
             , isOverdueLimitTime
             , isAllAmountRepay
             , repayWay
             , isOverdueLimitDays
             , isDownByPlanComponents
             , isDownByPlanAllComponents
             , orderNo
             , principalRepayChannel
             , assetRepayChannel
             -- ==== 新增透传 ====
             , isAssetPayOff
             , includeOrderNum
             , isProjectEnd
             , isIncludeOverPay
             , deductFlag
             , fundTag
             , isCardFund
             , payType
             , reason
             -- reason1 补丁（作用域缩小）
             , case when principalRepayChannel='PAYMENT'
                     and assetRepayChannel in ('DOCKING','BOTH_SIDE_DEDUCT','DOCKING_SPLIT_ACCOUNT')
                     and reason is null
                    then '兜底扣未分类原因'
                    else reason
               end as reason1
        FROM t4
    ) a
    LEFT JOIN (
        SELECT message, repayment_bill_no AS repayment_bill_no_1
        FROM ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
        WHERE ds = '${bizdate}'
          AND pay_channel = 'DOCKING'
          AND deduct_status = 'RECORD_FAILED'
        GROUP BY message, repayment_bill_no
    ) b ON a.repayment_bill_no = b.repayment_bill_no_1
    -- 新增：与映射表 v2 做精确匹配
    LEFT JOIN pdm_acctops.pdm_acctops_up_doudi_deduct_failed_reason_mapping_v2_df mapping
        ON b.message = mapping.reason_detail
    where ast_id not like '%LHHK%'
      and ast_id not like '%_FR%'
)

-- 线上线下一级原因分类
, t6 as (
    select stg_ord_no
         , stg_pla_no
         , ast_id
         , fud
         , stg_no
         , rep_mod
         , adjust_id
         , pay_channel
         , trans_date
         , term_repay_amt
         , repayment_bill_no_connect
         , repayment_bill_no
         , deduct_bill_no
         , uid
         , biz_serial
         , running_status
         , documents
         , isInDarkTime
         , isOverdueLimitTime
         , isAllAmountRepay
         , repayWay
         , isOverdueLimitDays
         , isDownByPlanComponents
         , isDownByPlanAllComponents
         , orderNo
         , principalRepayChannel
         , assetRepayChannel
         -- ==== 新增透传 ====
         , isAssetPayOff
         , includeOrderNum
         , isProjectEnd
         , isIncludeOverPay
         , deductFlag
         , fundTag
         , isCardFund
         , payType
         , reason
         , reason1
         , message1
         -- ==== reason_final：DOCKING失败统一加前缀 ====
         , case when rep_mod='ONLINE' then null
                when rep_mod='OFFLINE' and payType='WECHAT_PAY'               then '微信还款'
                when rep_mod='OFFLINE' and pay_channel in ('ALIPAY')          then '支付宝还款'
                when rep_mod='OFFLINE' and pay_channel in ('OFFLINE_REPAY')   then '对公线下还款'
                when rep_mod='OFFLINE' and biz_serial is null                 then '未关联策略交易'
                when rep_mod='OFFLINE' and principalRepayChannel='PAYMENT'    then reason1
                when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
                 and repayment_bill_no_1 is null                              then '异常情况未关联失败原因'
                when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
                 and repayment_bill_no_1 is not null
                  then concat('资方扣款失败返回：', coalesce(reason_total, message1))
           end as reason_final
         , case when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
                 and repayment_bill_no_1 is not null then message1 else null
           end as reason_detail
    from (
        select stg_ord_no
             , stg_pla_no
             , ast_id
             , fud
             , stg_no
             , rep_mod
             , adjust_id
             , pay_channel
             , trans_date
             , term_repay_amt
             , repayment_bill_no_connect
             , repayment_bill_no
             , deduct_bill_no
             , uid
             , biz_serial
             , running_status
             , documents
             , isInDarkTime
             , isOverdueLimitTime
             , isAllAmountRepay
             , repayWay
             , isOverdueLimitDays
             , isDownByPlanComponents
             , isDownByPlanAllComponents
             , orderNo
             , principalRepayChannel
             , assetRepayChannel
             -- ==== 新增透传 ====
             , isAssetPayOff
             , includeOrderNum
             , isProjectEnd
             , isIncludeOverPay
             , deductFlag
             , fundTag
             , isCardFund
             , payType
             , reason
             , reason1
             , message1
             , repayment_bill_no_1
        from t5
    ) a
    left join (
        select reason_detail, reason_total
        from pdm_acctops.pdm_acctops_up_doudi_deduct_failed_reason_mapping_v2_df
    ) b on a.message1 = b.reason_detail
)


-- ============================================================================
-- INSERT：写入当前分区 + UNION ALL 历史基线
-- ============================================================================
insert overwrite table pdm_acctops.pdm_acctops_doudi_deduction_reason_detail_df PARTITION (ds = '${bizdate}')
select stg_ord_no
     , stg_pla_no
     , ast_id
     , fud
     , stg_no
     , rep_mod
     , adjust_id
     , pay_channel
     , trans_date
     , term_repay_amt
     , repayment_bill_no_connect
     , repayment_bill_no
     , deduct_bill_no
     , uid
     , biz_serial
     , running_status
     , documents
     , isInDarkTime
     , isOverdueLimitTime
     , isAllAmountRepay
     , repayWay
     , isOverdueLimitDays
     , isDownByPlanComponents
     , isDownByPlanAllComponents
     , orderNo
     , principalRepayChannel
     , assetRepayChannel
     -- ==== 新增 8 列 ====
     , isAssetPayOff
     , includeOrderNum
     , isProjectEnd
     , isIncludeOverPay
     , deductFlag
     , fundTag
     , isCardFund
     , payType
     -- ==== 原有 ====
     , reason
     , reason1
     , message1
     , case when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
             and reason_final is null and reason_detail is not null
            then '资方扣款失败返回：待分类'
            else reason_final
       end as reason_final
     , reason_detail
from t6

union all

select stg_ord_no
     , stg_pla_no
     , ast_id
     , fud
     , stg_no
     , rep_mod
     , adjust_id
     , pay_channel
     , trans_date
     , term_repay_amt
     , repayment_bill_no_connect
     , repayment_bill_no
     , deduct_bill_no
     , uid
     , biz_serial
     , running_status
     , documents
     , isInDarkTime
     , isOverdueLimitTime
     , isAllAmountRepay
     , repayWay
     , isOverdueLimitDays
     , isDownByPlanComponents
     , isDownByPlanAllComponents
     , orderNo
     , principalRepayChannel
     , assetRepayChannel
     -- ==== 历史分区新增列用 NULL ====
     , NULL as isAssetPayOff
     , NULL as includeOrderNum
     , NULL as isProjectEnd
     , NULL as isIncludeOverPay
     , NULL as deductFlag
     , NULL as fundTag
     , NULL as isCardFund
     , NULL as payType
     -- ==== 原有 ====
     , reason
     , reason1
     , message_1 as message1
     , reason_final
     , reason_detail
from pdm_acctops.pdm_acctops_doudi_deduction_reason_detail_df
where ds = '20260531';

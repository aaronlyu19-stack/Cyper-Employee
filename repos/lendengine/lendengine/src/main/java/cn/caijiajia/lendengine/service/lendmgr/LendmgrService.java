package cn.caijiajia.lendengine.service.lendmgr;

import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.Converter;
import cn.caijiajia.lendengine.common.bo.lendmgr.PollOrderQueryBo;
import cn.caijiajia.lendengine.common.bo.lendmgr.StockOrderDetailBo;
import cn.caijiajia.lendengine.common.bo.lendmgr.TotalStockOrderDataBo;
import cn.caijiajia.lendengine.common.bo.lendmgr.TotalStockOrderDataByBankBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.lendmgr.PollOrderQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderDetailQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderQueryReq;
import cn.caijiajia.lendengine.common.resp.lendmgr.PollOrderQueryResp;
import cn.caijiajia.lendengine.common.resp.lendmgr.StockOrderDetailResp;
import cn.caijiajia.lendengine.common.resp.lendmgr.StockOrderQueryResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Name: cn.caijiajia.lendengine.service.lendmgr<br>
 * Date: 2020-04-13<br>
 * Time: 11:32<br>
 *
 * @author zhangzhiwei
 */
@Service
@Slf4j
public class LendmgrService {

    private final static String dateFormat = "yyyy-MM-dd HH:mm:ss";
    @Resource(name = "jdbcTemplate")
    private JdbcTemplate jdbcTemplate;
    @Resource
    private PersonasFeignClient personasFeignClient;
    @Resource
    private ModelMapper modelMapper;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @SuppressWarnings("unused")
    private BeanPropertyRowMapper<T> rowMapper = new BeanPropertyRowMapper<T>() {
        @Override
        protected void initBeanWrapper(BeanWrapper bw) {
            super.initBeanWrapper(bw);
        }
    };

    /**
     * 轮询放款查询
     *
     * @param pollOrderQueryReq
     * @return
     */
    public PollOrderQueryResp queryPollOrder(PollOrderQueryReq pollOrderQueryReq) {
        //参数如果都为空，不允许查询
        Boolean validReq = false;

        String uid = getUidByMobile(pollOrderQueryReq.getMobile(), pollOrderQueryReq.getUid());
        StringBuilder lendRecordSql = new StringBuilder(" select record.id, record.biz_type, record.uid, record.order_no, record.biz_serial, record.asset_bank, " +
                "record.asset_product_id, record.created_at, record.updated_at, record.version_number, record.status_desc, " +
                "record.lend_status, record.lend_card_id from t_lend_record record left join t_lend_apply apply on record.order_no = apply.order_no" +
                " where 1=1 ");
        List<Object> params = new ArrayList<>();
        if (StringUtils.isNotEmpty(uid)) {
            validReq = true;
            lendRecordSql.append(" and record.uid = ?");
            params.add(uid);
        }
        if (StringUtils.isNotEmpty(pollOrderQueryReq.getOrderNo())) {
            validReq = true;
            lendRecordSql.append(" and record.order_no = ?");
            params.add(pollOrderQueryReq.getOrderNo());
        }
        if (StringUtils.isNotEmpty(pollOrderQueryReq.getBeginDate()) && StringUtils.isNotEmpty(pollOrderQueryReq.getEndDate())) {
            lendRecordSql.append(" and record.created_at between ? and ? ");
            params.add(pollOrderQueryReq.getBeginDate());
            params.add(pollOrderQueryReq.getEndDate());
        } else {
            //默认查询最近一个月的数据
            DateTime now = new DateTime();
            lendRecordSql.append(" and record.created_at between ? and ?");
            params.add(LendengineCommonUtils.getDateStr(now.minusMonths(1).toDate(), dateFormat));
            params.add(LendengineCommonUtils.getDateStr(now.toDate(), dateFormat));
        }
        if (!validReq) {
            throw new CjjClientException(ErrorRspCode.REQ_NOT_NULL.getCode(), ErrorRspCode.REQ_NOT_NULL.getMsg());
        }
        lendRecordSql.append(" order by record.created_at desc limit ?,?");
        params.add((pollOrderQueryReq.getStartIndex() - 1) * pollOrderQueryReq.getPageSize());
        params.add(pollOrderQueryReq.getPageSize());
        List<Map<String, Object>> lendRecords = jdbcTemplate.queryForList(lendRecordSql.toString(), params.toArray());

        if (CollectionUtils.isNotEmpty(lendRecords)) {
            return PollOrderQueryResp.builder()
                    .pollOrderQueryBo(convertToResp(lendRecords))
                    .totalCnt(getCount(pollOrderQueryReq, uid))
                    .build();
        }
        return null;
    }

    private Long getCount(PollOrderQueryReq pollOrderQueryReq, String uid) {
        StringBuilder lendRecordSql = new StringBuilder();
        lendRecordSql.append(" select count(*) as count from t_lend_record record left join t_lend_apply apply on record.order_no = apply.order_no" +
                " where 1=1 ");
        List<Object> params = Lists.newArrayList();
        if (StringUtils.isNotEmpty(uid)) {
            lendRecordSql.append(" and record.uid = ?");
            params.add(uid);
        }
        if (StringUtils.isNotEmpty(pollOrderQueryReq.getOrderNo())) {
            lendRecordSql.append(" and record.order_no = ?");
            params.add(pollOrderQueryReq.getOrderNo());
        }
        if (StringUtils.isNotEmpty(pollOrderQueryReq.getBeginDate()) && StringUtils.isNotEmpty(pollOrderQueryReq.getEndDate())) {
            lendRecordSql.append(" and record.created_at between ? and ?");
            params.add(pollOrderQueryReq.getBeginDate());
            params.add(pollOrderQueryReq.getEndDate());
        } else {
            DateTime now = new DateTime();
            lendRecordSql.append(" and record.created_at between '" + LendengineCommonUtils.getDateStr(now.minusMonths(1).toDate(), dateFormat)
                    + "' and '" + LendengineCommonUtils.getDateStr(now.toDate(), dateFormat) + "'");
        }
        Map<String, Object> countMap = jdbcTemplate.queryForMap(lendRecordSql.toString(), params.toArray());
        return (Long) countMap.get("count");
    }

    private List<PollOrderQueryBo> convertToResp(List<Map<String, Object>> lendRecords) {
        List<PollOrderQueryBo> pollOrderQueryBos = Lists.newArrayList();
        for (Map<String, Object> lendRecord : lendRecords) {
            pollOrderQueryBos.add(PollOrderQueryBo.builder()
                    .uid(lendRecord.get("uid").toString())
                    .orderNo(lendRecord.get("order_no").toString())
                    .businessType(BizTypeCode.valueOf(lendRecord.get("biz_type").toString()).getCaption())
                    .bank(lendRecord.get("asset_bank").toString())
                    .bankName(BankEnum.valueOf(lendRecord.get("asset_bank").toString()).getBankName())
                    .assetProduct(lendRecord.get("asset_product_id").toString())
                    .status(LendApplyStatus.valueOf(lendRecord.get("lend_status").toString()).getCaption())
                    .statusDesc(lendRecord.get("status_desc").toString())
                    .createdAt(LendengineCommonUtils.getDateStr(new DateTime(lendRecord.get("created_at")).toDate(), "yyyy-MM-dd HH:mm:ss"))
                    .updatedAt(LendengineCommonUtils.getDateStr(new DateTime(lendRecord.get("updated_at")).toDate(), "yyyy-MM-dd HH:mm:ss"))
                    .build());
        }
        return pollOrderQueryBos;
    }


    /**
     * 积压订单报表
     *
     * @param stockOrderQueryReq
     * @return
     */
    public StockOrderQueryResp queryStackOrderData(StockOrderQueryReq stockOrderQueryReq) {
        if (CollectionUtils.isEmpty(stockOrderQueryReq.getBanks()) && StringUtils.isEmpty(stockOrderQueryReq.getCreatedDate())) {
            throw new CjjClientException(ErrorRspCode.REQ_NOT_NULL.getCode(), ErrorRspCode.REQ_NOT_NULL.getMsg());
        }
        StockOrderQueryResp stockOrderQueryResp = new StockOrderQueryResp();
        //组装数据
        buildStockData(stockOrderQueryResp, stockOrderQueryReq);
        return stockOrderQueryResp;

    }

    private void buildStockData(StockOrderQueryResp stockOrderQueryResp, StockOrderQueryReq stockOrderQueryReq) {
        List<Object> paramsByBank = Lists.newArrayList();
        StringBuilder sqlByBank = getStockDataSql(true, stockOrderQueryReq, paramsByBank);
        List<Object> paramsNoBank = Lists.newArrayList();
        StringBuilder sqlNoBank = getStockDataSql(false, stockOrderQueryReq, paramsNoBank);


        List<TotalStockOrderDataByBankBo> stockOrderDataBos = ConvertUtils.convertByMapper(jdbcTemplate.queryForList(sqlByBank.toString(), paramsByBank.toArray()),
                TotalStockOrderDataByBankBo.class, modelMapper);
        //bank转中文名称
        stockOrderDataBos.stream().forEach(stockOrderDataBo ->
                stockOrderDataBo.setBankName(BankEnum.valueOf(stockOrderDataBo.getBank()).getBankName()));
        //积压订单报表
        stockOrderQueryResp.setTotalStockOrderDataByBankBos(stockOrderDataBos);

        //总积压数据
        List<TotalStockOrderDataBo> stockOrderDataDetailBos = ConvertUtils.convertByMapper(jdbcTemplate.queryForList(sqlNoBank.toString(), paramsNoBank.toArray()),
                TotalStockOrderDataBo.class, modelMapper);

        stockOrderQueryResp.setTotalStockOrderDataBo(CollectionUtils.isNotEmpty(stockOrderDataDetailBos) ? stockOrderDataDetailBos.get(0) : null);
    }

    //积压订单的sql
    private StringBuilder getStockDataSql(Boolean queryByBank, StockOrderQueryReq stockOrderQueryReq, List<Object> params) {
        StringBuilder sql = new StringBuilder("select  sum(lend_amount) as totalStockAmount,\n" +
                "count(order_no) as totalStockCnt,\n" +
                "sum(IF(apply_status='pushHold', lend_amount, 0)) as leStockAmount,\n" +
                "count(IF(apply_status='pushHold',order_no, NULL)) as leStockCnt,\n" +
                "sum(IF(apply_status='auditing', lend_amount, 0)) as riskStockAmount,\n" +
                "count(IF(apply_status='auditing',order_no, NULL)) as riskStockCnt,\n" +
                "sum(IF(apply_status='lending', lend_amount, 0)) as fundCoreStockAmount,\n" +
                "count(IF(apply_status='lending',order_no, NULL)) as fundCoreStockCnt ");
        if (queryByBank) {
            sql.append(", asset_bank as bank, asset_product_id as bankName  ");
        }

        sql.append("from t_lend_apply where apply_status in ('auditing', 'lending', 'pushHold') ");

        if (CollectionUtils.isNotEmpty(stockOrderQueryReq.getBanks())) {
            List<String> banks = stockOrderQueryReq.getBanks();
            buildBanks(sql, banks, params);
        }
        if (StringUtils.isNotEmpty(stockOrderQueryReq.getCreatedDate())) {
            sql.append(" and created_at > ?");
            params.add(stockOrderQueryReq.getCreatedDate());
        }
        if (queryByBank) {
            sql.append(" group by asset_product_id  order by totalStockAmount desc;");
        }
        return sql;
    }

    /**
     * 积压订单详情
     *
     * @param stockOrderDetailQueryReq
     * @return
     */
    public StockOrderDetailResp queryStockOrderDetail(StockOrderDetailQueryReq stockOrderDetailQueryReq) {
        //参数校验
        if (CollectionUtils.isEmpty(stockOrderDetailQueryReq.getBanks()) && StringUtils.isEmpty(stockOrderDetailQueryReq.getUid())
                && StringUtils.isEmpty(stockOrderDetailQueryReq.getOrderNo()) && CollectionUtils.isEmpty(stockOrderDetailQueryReq.getStockAts())
                && StringUtils.isEmpty(stockOrderDetailQueryReq.getMobile())
                && StringUtils.isEmpty(stockOrderDetailQueryReq.getBeginDate()) && StringUtils.isEmpty(stockOrderDetailQueryReq.getEndDate())) {
            throw new CjjClientException();
        }
        String uid = getUidByMobile(stockOrderDetailQueryReq.getMobile(), stockOrderDetailQueryReq.getUid());
        stockOrderDetailQueryReq.setUid(uid);
        List<Object> params = new ArrayList<>();
        StringBuilder sql = stockDataDetailSql().append(stockDataDetailCommonSql(stockOrderDetailQueryReq, false, params));
        List<StockOrderDetailBo> stockOrderDetails = ConvertUtils.convert(jdbcTemplate.queryForList(sql.toString(), params.toArray()),
                new Converter<Map<String, Object>, StockOrderDetailBo>() {
                    @Override
                    public StockOrderDetailBo convert(Map<String, Object> source) {
                        StockOrderDetailBo stockOrderDetailBo = modelMapper.map(source, StockOrderDetailBo.class);
                        return StockOrderDetailBo
                                .builder()
                                .uid(stockOrderDetailBo.getUid())
                                .orderNo(stockOrderDetailBo.getOrderNo())
                                .amount(stockOrderDetailBo.getAmountFormat() == null ? "0" : stockOrderDetailBo.getAmountFormat().toString())
                                .stockAt(convertStatus(stockOrderDetailBo.getStockAt()))
                                .bank(stockOrderDetailBo.getBank())
                                .bankName(StringUtils.isNotEmpty(stockOrderDetailBo.getBankName()) ? BankEnum.valueOf(stockOrderDetailBo.getBankName()).getBankName() : "")
                                .createdDate(LendengineCommonUtils.getDateStr(stockOrderDetailBo.getCreatedAt(), "yyyy-MM-dd HH:mm:ss"))
                                .updatedDate(LendengineCommonUtils.getDateStr(stockOrderDetailBo.getUpdatedAt(), "yyyy-MM-dd HH:mm:ss"))
                                .build();
                    }
                });
        params = new ArrayList<>();
        return StockOrderDetailResp.builder()
                .stockOrderDetailBos(stockOrderDetails)
                .totalCnt((Long) jdbcTemplate.queryForMap(countStockDataDetailSql()
                        .append(stockDataDetailCommonSql(stockOrderDetailQueryReq, true, params)).toString(), params.toArray()).get("count"))
                .build();

    }

    private StringBuilder countStockDataDetailSql() {
        StringBuilder sql = new StringBuilder("select  count(*) as count  ");
        return sql;
    }

    private StringBuilder stockDataDetailSql() {

        StringBuilder sql = new StringBuilder("select  sum(lend_amount) as amountFormat,\n" +
                "count(order_no) as totalStockOrderCnt, asset_product_id as bank,  asset_bank as bankName, " +
                "apply_status as stockAt , order_no as orderNo , uid , " +
                "created_at as createdAt, updated_at as updatedAt ");
        return sql;
    }

    /**
     * 拼接积压订单详情的列表和总数的sql
     *
     * @param stockOrderDetailQueryReq
     * @param isCount
     * @param params
     * @return
     */
    private StringBuilder stockDataDetailCommonSql(StockOrderDetailQueryReq stockOrderDetailQueryReq, Boolean isCount, List<Object> params) {
        StringBuilder sql = new StringBuilder(" from t_lend_apply where 1=1 ");

        if (CollectionUtils.isNotEmpty(stockOrderDetailQueryReq.getStockAts())) {
            sql.append(" and apply_status in (");
            appendCommonSql(stockOrderDetailQueryReq.getStockAts(), sql, params);
        } else {
            sql.append(" and apply_status in ('auditing', 'lending', 'pushHold') ");
        }
        if (CollectionUtils.isNotEmpty(stockOrderDetailQueryReq.getBanks())) {
            List<String> banks = stockOrderDetailQueryReq.getBanks();
            buildBanks(sql, banks, params);
        }
        if (StringUtils.isNotEmpty(stockOrderDetailQueryReq.getBeginDate()) && StringUtils.isNotEmpty(stockOrderDetailQueryReq.getEndDate())) {
            sql.append(" and created_at between ? and ?");
            params.add(stockOrderDetailQueryReq.getBeginDate());
            params.add(stockOrderDetailQueryReq.getEndDate());
        }
        if (StringUtils.isNotEmpty(stockOrderDetailQueryReq.getOrderNo())) {
            sql.append(" and order_no = ?");
            params.add(stockOrderDetailQueryReq.getOrderNo());
        }
        if (StringUtils.isNotEmpty(stockOrderDetailQueryReq.getUid())) {
            sql.append(" and uid = ?");
            params.add(stockOrderDetailQueryReq.getUid());
        }
        if (!isCount) {
            sql.append(" group by uid, order_no, asset_product_id, apply_status ");
            sql.append(" order by created_at desc limit ? , ?");
            params.add((stockOrderDetailQueryReq.getStartIndex() - 1) * stockOrderDetailQueryReq.getPageSize());
            params.add(stockOrderDetailQueryReq.getPageSize());
        }
        return sql;
    }

    private void buildBanks(StringBuilder sql, List<String> banks, List<Object> params) {
        sql.append(" and ( ");
        StringBuilder sqlIn = assemblingSqlIn(banks, params);
        sql.append(" asset_product_id in (").append(sqlIn);
        sqlIn = assemblingSqlIn(banks, params);
        sql.append(" or asset_bank in (").append(sqlIn);
        sql.append(" ) ");
    }

    private StringBuilder appendCommonSql(List<String> lists, StringBuilder sql, List<Object> params) {
        return getStringBuilder(lists, sql, params);
    }

    private StringBuilder getStringBuilder(List<String> lists, StringBuilder sql, List<Object> params) {
        int index = 0;
        for (String value : lists) {
            if (index != 0) {
                sql.append(",");
            }
            sql.append("?");
            params.add(value);
            index++;
        }
        sql.append(" )");
        return sql;
    }

    private StringBuilder assemblingSqlIn(List<String> lists, List<Object> params) {
        StringBuilder sql = new StringBuilder();
        return getStringBuilder(lists, sql, params);
    }


    private String getUidByMobile(String mobile, String uid) {
        if (StringUtils.isEmpty(mobile)) {
            return uid;
        }
        // 根据手机号获取uid
        String uidByMobile = getUidByMobile(mobile);
        if (StringUtils.isNotEmpty(uid) && StringUtils.isNotEmpty(mobile)
                && !uid.equals(uidByMobile)) {
            throw new CjjClientException(ErrorRspCode.UID_NOT_EQUAL.getCode(), ErrorRspCode.UID_NOT_EQUAL.getMsg());
        }
        return uidByMobile;
    }

    private String getUidByMobile(String mobile) {
        String uid = "";
        if (StringUtils.isNotEmpty(mobile)) {
            UserApplyInfoReq req = UserApplyInfoReq.builder()
                    .mobile(mobile)
                    .build();

            List<UserApplyInfoResp> userApplyInfoResps;
            if (GrayUtil.inGray(uid)) {
                userApplyInfoResps = customerFeignClientProxy.getUserApplyInfo(req);
            } else {
                userApplyInfoResps = personasFeignClient.getUserApplyInfo(req);
            }
            if (CollectionUtils.isNotEmpty(userApplyInfoResps)) {
                List<UserApplyInfoResp> applyInfoResps = userApplyInfoResps.stream().filter(userApplyInfoResp ->
                        !"jxd".equals(userApplyInfoResp.getChannel())).collect(Collectors.toList());
                uid = CollectionUtils.isNotEmpty(applyInfoResps) ? applyInfoResps.get(0).getUid() : "";
            }
        }
        return uid;
    }

    private String convertStatus(String lendStatus) {
        if ("lending".equals(lendStatus)) {
            return "资金";
        }
        if ("auditing".equals(lendStatus)) {
            return "风控";
        }
        if ("pushHold".equals(lendStatus)) {

            return "LE";
        }
        return null;
    }
}

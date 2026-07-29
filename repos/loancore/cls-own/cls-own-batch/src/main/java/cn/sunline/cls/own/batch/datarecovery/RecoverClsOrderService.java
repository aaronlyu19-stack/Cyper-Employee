package cn.sunline.cls.own.batch.datarecovery;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.batch.dataphin.DataphinTaskGatewayService;
import cn.sunline.cls.own.batch.dataphin.DataphinProjectGatewayService;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTask;
import cn.sunline.cls.own.batch.dataphin.bo.DataProject;
import cn.sunline.cls.own.batch.dataphin.enums.DPResultCodeEnum;
import cn.sunline.cls.own.batch.datarecovery.bo.ClsOrderNewBo;
import cn.sunline.common.DateUtils;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2024-01-17 10:45
 **/

@Service
public class RecoverClsOrderService {
    private Logger log = LoggerFactory.getLogger(getClass());

    private final String template = "SELECT * FROM ${projectName}.${tableName}" +
            " WHERE ds = '${bizDate}' and bill_no in (${billNos}) and  ext_biz_order_id is not null and repay_info is not null ";

    private final String DATE_FORMAT = "yyyy-MM-dd";
    private final String DATETIME_STAMP_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Autowired
    private DataphinProjectGatewayService dwProjectGatewayService;

    @Autowired
    private DataphinTaskGatewayService dpTaskGatewayService;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsOrder qClsOrder = QClsOrder.clsOrder;

    @Autowired
    private JdbcOperations jdbcTemplate;

    /**
     * 执行数据恢复
     * @param orderNos
     */
    @Transactional(rollbackFor = RuntimeException.class)
    public void recoveryProcess(List<String> orderNos){
        Map<String, String> sqlParams = buildDpSQLParams(orderNos);
        StringSubstitutor substitutor = new StringSubstitutor(sqlParams);
        String executeSql = substitutor.replace(template);
        DataProject project = dwProjectGatewayService.getDateProject(loanCoreAppConfig.getClsOrderRecoveryCfg().getProjectName());
        if(project == null){
            throw new CjjClientException(DPResultCodeEnum.ILLEGAL_OPERATE.getCode(), "空间不存在");
        }
        ComputeTask computeTask = dpTaskGatewayService.submitComputeTask(project.getProjectId(), executeSql);
        if (CollectionUtils.isEmpty(computeTask.getFieldValuesList())) {
            log.info("查询数据为空");
            return;
        }
        List<ClsOrderNewBo> orders = new ArrayList<>();
        Map<String, String> mapping = columnMapping(ClsOrderNewBo.class);
        List<String> fieldNameList = computeTask.getFieldNameList();
        for (List<String> strings : computeTask.getFieldValuesList()) {
            ClsOrderNewBo clsOrder = fillBeanValue(mapping, fieldNameList, strings);
            orders.add(clsOrder);

        }
        List<Long> ids = orders.stream().map(ClsOrderNewBo::getId).collect(Collectors.toList());

        List<ClsOrder> existClsOrders = new JPAQueryFactory(em).selectFrom(qClsOrder).where(qClsOrder.id.in(ids)).fetch();
        if(CollectionUtils.isNotEmpty(existClsOrders)){
            List<Long> existIds = existClsOrders.stream().map(ClsOrder::getId).collect(Collectors.toList());
            orders = orders.stream().filter(item -> !existIds.contains(item.getId())).collect(Collectors.toList());
        }
        if(CollectionUtils.isEmpty(orders)){
            log.info("数据全部已存在");
            return;
        }
        saveClsOrder(orders);
    }

    /**
     * 对象填充值
     * @param mapping
     * @param fieldNameList
     * @param item
     * @return
     */
    private ClsOrderNewBo fillBeanValue(Map<String, String> mapping, List<String> fieldNameList, List<String> item){
        ClsOrderNewBo clsOrder = new ClsOrderNewBo();
        Class<?> clazz = clsOrder.getClass();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DATETIME_STAMP_FORMAT);
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
        try {
            for (String column : fieldNameList) {// 通过字段名获取指定的Field对象
                if("ds".equals(column)){
                    continue;
                }
                Field field = clazz.getDeclaredField(mapping.get(column));
                // 设置访问权限为true
                field.setAccessible(true);

                // 设置字段的新值
                int index = fieldNameList.indexOf(column);
                if (StringUtils.isBlank(item.get(index))) {
                    continue;
                }
                if("\\N".equals(item.get(index))){
                    field.set(clsOrder, null);
                    continue;
                }
                if (field.getType().isAssignableFrom(Long.class)) {
                    field.set(clsOrder, Long.valueOf(item.get(index)));
                } else if (field.getType().isAssignableFrom(BigDecimal.class)) {
                    field.set(clsOrder, new BigDecimal(item.get(index)));
                } else if (field.getType().isAssignableFrom(Date.class)) {
                    Temporal temporal = field.getDeclaredAnnotation(Temporal.class);
                    if(TemporalType.DATE.equals(temporal.value())){
                        field.set(clsOrder, DateUtils.format(dateFormat.parse(item.get(index)), DATE_FORMAT));
                    }else if(TemporalType.TIMESTAMP.equals(temporal.value())){
                        field.set(clsOrder, DateUtils.format(simpleDateFormat.parse(item.get(index)), DATETIME_STAMP_FORMAT));
                    }
                } else if (field.getType().isAssignableFrom(Integer.class)) {
                    field.set(clsOrder, Integer.valueOf(item.get(index)));
                } else if (field.getType().isEnum()) {
                    field.set(clsOrder, Enum.valueOf((Class) field.getType(), item.get(index)));
                } else {
                    field.set(clsOrder, item.get(index));
                }
            }

        }catch (Exception e){
            throw new CjjClientException(DPResultCodeEnum.ILLEGAL_OPERATE.getCode(), "组装数据异常");
        }

        return clsOrder;

    }

    /**
     * 列名映射
     * @param clazz
     * @return
     */
    private Map<String, String> columnMapping(Class<?> clazz){
        Map<String, String> mapping = new HashMap<>();
        try {
            Field[] fields = clazz.getDeclaredFields();
            for (Field field1: fields) {
                if(CollectionUtils.isEmpty(Arrays.asList(field1.getDeclaredAnnotations()))){
                    continue;
                }
                Column column = field1.getDeclaredAnnotation(Column.class);
                mapping.put(column.name().toLowerCase(),field1.getName());
            }
        } catch (Exception e) {
            throw new CjjClientException(DPResultCodeEnum.ILLEGAL_OPERATE.getCode(), "列名映射异常");
        }
        return mapping;

    }

    /**
     * 组装请求sql参数
     * @param orderNos
     * @return
     */
    private Map<String, String> buildDpSQLParams(List<String> orderNos) {
        Map<String, String> sqlParams = new HashMap<>();
        sqlParams.put("projectName", loanCoreAppConfig.getClsOrderRecoveryCfg().getProjectName());
        sqlParams.put("tableName", loanCoreAppConfig.getClsOrderRecoveryCfg().getTableName());
        sqlParams.put("bizDate", DateUtils.format(DateUtils.addDays(new Date(), -1), DateUtils.YYYYMMDD));
        orderNos = orderNos.stream().map(item -> StringUtils.join("'", item,"'")).collect(Collectors.toList());
        sqlParams.put("billNos", StringUtils.join(orderNos,","));
        return sqlParams;
    }

    /**
     * 保存数据
     * @param orders
     */
    private void saveClsOrder(List<ClsOrderNewBo> orders){
        orders.forEach(clsOrder -> {
            Object[] args = new Object[]{clsOrder.getId(),
                    clsOrder.getOrg(),
                    clsOrder.getOrderId(),
                    clsOrder.getCustId(),
                    clsOrder.getUid(),
                    clsOrder.getProductCd(),
                    clsOrder.getLoanAcctNo(),
                    clsOrder.getBillNo(),
                    clsOrder.getStmtNo(),
                    clsOrder.getPayOrgCd(),
                    clsOrder.getPayChannel(),
                    clsOrder.getOrderType(),
                    clsOrder.getOrderBrief(),
                    clsOrder.getOrderAmt(),
                    clsOrder.getOrderStatus(),
                    clsOrder.getDealAmt(),
                    clsOrder.getDealTime(),
                    clsOrder.getSetupDate(),
                    clsOrder.getPostDate(),
                    clsOrder.getPostingFlag(),
                    clsOrder.getRespCode(),
                    clsOrder.getRespMemo(),
                    clsOrder.getExRespCode(),
                    clsOrder.getExRespMemo(),
                    clsOrder.getSendTime(),
                    clsOrder.getRespTime(),
                    clsOrder.getClearDate(),
                    clsOrder.getClearStatus(),
                    clsOrder.getClearMemo(),
                    clsOrder.getIsOnline(),
                    clsOrder.getInstrType(),
                    clsOrder.getPayFlag(),
                    clsOrder.getTerminalType(),
                    clsOrder.getExSystem(),
                    clsOrder.getOrigOrderId(),
                    clsOrder.getCoupInfo(),
                    clsOrder.getRepayInfo(),
                    clsOrder.getExtBizOrderId(),
                    clsOrder.getExtOrderType(),
                    clsOrder.getLoanTerm(),
                    clsOrder.getBusinessType(),
                    clsOrder.getGuaranteeFee(),
                    clsOrder.getWorkOrderType(),
                    clsOrder.getChannel(),
                    clsOrder.getLockTermDetails(),
                    clsOrder.getCreatedAt(),
                    clsOrder.getCreatedBy(),
                    clsOrder.getUpdatedAt(),
                    clsOrder.getUpdatedBy(),
                    clsOrder.getJpaVersion()};

            jdbcTemplate.update("INSERT INTO cls_order\n" +
                    "(id, org, order_id, cust_id, uid, product_cd, loan_acct_no, bill_no, stmt_no, pay_org_cd, pay_channel, order_type, order_brief, order_amt, order_status, deal_amt, deal_time, setup_date, post_date, posting_flag, resp_code, resp_memo, ex_resp_code, ex_resp_memo, send_time, resp_time, clear_date, clear_status, clear_memo, is_online, instr_type, pay_flag, terminal_type, ex_system, orig_order_id, coup_info, repay_info, ext_biz_order_id, ext_order_type, loan_term, business_type, guarantee_fee, work_order_type, channel, lock_term_details, created_at, created_by, updated_at, updated_by, jpa_version)\n" +
                    "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", args);

        });
    }

}

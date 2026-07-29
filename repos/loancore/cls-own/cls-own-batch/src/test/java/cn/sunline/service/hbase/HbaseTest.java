package cn.sunline.service.hbase;

import cn.caijiajia.hbase.starter.exception.ResultParseException;
import cn.caijiajia.hbase.starter.template.HbaseTemplate;
import cn.caijiajia.hbase.starter.util.TypeHandlerUtil;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.common.spring.ServiceDaemon;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.lindorm.client.core.utils.Bytes;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.apache.hadoop.hbase.CompareOperator;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.filter.Filter;
import org.apache.hadoop.hbase.filter.FilterList;
import org.apache.hadoop.hbase.filter.SingleColumnValueFilter;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/1/13.
 */
@Profile("local")
public class HbaseTest extends BaseTest {

    @Autowired
    private HbaseTemplate hbaseTemplate;
    @Autowired
    private LoanInquirer loanInquirer;

    @Test
    public void getConfig() throws Exception {
        String billNo = "AS202105281000042";
        Gson gson = new GsonBuilder().setDateFormat("yyy-MM-dd HH:mm:ss").create();
        ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
        List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(billNo);
//
//
//        if (!hbaseTemplate.existTable("ossplus:cls_term_arch_info")) {
//            //创建表
//            hbaseTemplate.createTable("ossplus:cls_term_arch_info", Lists.newArrayList("t"));
//        }
        Map<String,ClsTermArchInfo> termArchInfoMap = new HashMap<>();
        for (ClsTerm clsTerm : clsTerms) {
            //保存
            ClsTermArchInfo clsTermArchInfo = new ClsTermArchInfo();
            clsTermArchInfo.setTermId(clsTerm.getTermId());
            clsTermArchInfo.setBillNo(billNo);
            clsTermArchInfo.setUid(loan.getUid());
            clsTermArchInfo.setCusOrderNo(loan.getCusOrderNo());
            clsTermArchInfo.setClsLoan(loan);
            clsTermArchInfo.setClsTerm(clsTerm);
//            hbaseTemplate.saveByRowKey(clsTermArchInfo,clsTermArchInfo.getTermId());
            termArchInfoMap.put(clsTerm.getTermId(), clsTermArchInfo);
        }

        hbaseTemplate.saveBatch(termArchInfoMap);

        Scan scan = new Scan();

        //MUST_PASS_ALL（全部满足）,MUST_PASS_ONE（满足一条）默认MUST_PASS_ALL
        FilterList filterList = new FilterList(FilterList.Operator.MUST_PASS_ALL);

        //日期范围筛选（指定日期格式）
//        Filter filter = new SingleColumnValueFilter(Bytes.toBytes("f"),Bytes.toBytes("create_time"), CompareOperator.GREATER_OR_EQUAL, Bytes.toBytes("2021-12-13 14:57:00"));

        //数值类型筛选（注意数值类型，必须使用OrderedBytes进行字节转码）
        Filter filter1 = new SingleColumnValueFilter(Bytes.toBytes("f"),Bytes.toBytes("bill_no"), CompareOperator.EQUAL, billNo.getBytes());
        filterList.addFilter(filter1);
        scan.setFilter(filterList);

        //自定义scan fileter查询hbase
        List<ClsTermArchInfo> clsTermArchInfos = hbaseTemplate.find(scan, 10000, ClsTermArchInfo.class);
        for (ClsTermArchInfo clsTermArchInfo : clsTermArchInfos) {
            System.out.println(JSONObject.toJSONString(clsTermArchInfo));
//            String clsLoan = clsTermArchInfo.getClsLoan();
//            ClsLoan loan1 = gson.fromJson(clsLoan, new TypeToken<ClsLoan>() {
//            }.getType());
//            System.out.println(loan1);
        }


        //根据startRow和endRow进行rowkey的范围查询
//        List<Student> all = hbaseTemplate.findAllByStartAndEndRow("a1", "b2", 11, Student.class);
//        for (Student student1 : all) {
//            System.out.println(JSONObject.toJSONString(student1));
//        }

        //分页查询
//        Filter pageFilter = new PageFilter(10);
//        Scan pageScan = new Scan();
//        pageScan.setFilter(pageFilter);
        //分页查询必须指定从哪个rowKey开始，不指定默认从头开始
//        pageScan.withStartRow("a1".getBytes(),false);
//        List<Student> pageAll= hbaseTemplate.findByPage(scan, Student.class);
//        for (Student student1 : pageAll) {
//            System.out.println(JSONObject.toJSONString(student1));
//        }


//        判断表是否存在
//        if (!hbaseTemplate.existTable("ossplus:simple_business_config")) {
//            //创建表
//            hbaseTemplate.createTable("ossplus:simple_business_config", Lists.newArrayList("f"));
//        }
//
//
//        Map<String, Map<String, Object>> allmap = new HashMap<>();
//        try {
//            while (rs.next()) {
//                Map<String, Object> map = new HashMap<>();
//                ResultSetMetaData md = rs.getMetaData();
//                int columnCount = 0;
//                columnCount = md.getColumnCount();
//                for (int i = 1; i <= columnCount; i++) {
//                    map.put(md.getColumnName(i), TypeHandlerUtil.typeCast(rs,md.getColumnType(i),i));
//                }
//                allmap.put(rs.getString("id"),map);
//            }
//        } catch (SQLException e) {
//            throw new ResultParseException(e.getMessage());
//        }
//        //jdbc查询结果，批量插入
//        hbaseTemplate.saveBatch("ossplus:simple_business_config","f",allmap,new HashMap<>());

    }
}

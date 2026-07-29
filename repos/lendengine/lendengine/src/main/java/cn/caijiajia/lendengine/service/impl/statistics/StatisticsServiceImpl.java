package cn.caijiajia.lendengine.service.impl.statistics;

import cn.caijiajia.lendengine.controller.request.CountMonitorReq;
import cn.caijiajia.lendengine.controller.response.CountMonitorResp;
import cn.caijiajia.lendengine.service.statistics.IStatisticsService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-06 下午6:59
 */
@Service
@Slf4j
public class StatisticsServiceImpl implements IStatisticsService {
    @Resource(name = "jdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 借款统计监控借口
     *
     * @Param: countMonitorReq
     * @return: CountMonitorResp
     */
    @Override
    public CountMonitorResp businessMonitor(CountMonitorReq countMonitorReq) {
        CountMonitorResp countMonitorResp = new CountMonitorResp();
        List<CountMonitorResp.TableVo> tableVoList = Lists.newArrayList();
        if (countMonitorReq != null && !CollectionUtils.isEmpty(countMonitorReq.getReqVoList())) {
            for (CountMonitorReq.ReqVo reqVo : countMonitorReq.getReqVoList()) {
                this.buildTableVo(reqVo, tableVoList);
            }
        }
        countMonitorResp.setTableVoList(tableVoList);
        return countMonitorResp;
    }

    //根据sql统计
    public void buildTableVo(CountMonitorReq.ReqVo reqVo, List<CountMonitorResp.TableVo> tableVoList) {
        List<Map<String, String>> fieldName = this.buildFieldName(reqVo.getColumnName());
        List<Map<String, String>> fieldValues = Lists.newArrayList();
        List<String> sqlList = reqVo.getSql();
        for (String sql : sqlList) {
            List<String> list = this.queryStringList(sql);
            if (!CollectionUtils.isEmpty(list)) {
                this.buildFieldValues(list, fieldValues, reqVo.getRowName());
            }
        }
        tableVoList.add(CountMonitorResp.TableVo.builder()
                .title(reqVo.getTitle())
                .showHeader(reqVo.getShowHeader())
                .fieldName(fieldName)
                .fieldValues(fieldValues)
                .build());
    }

    //表内容
    public void buildFieldValues(List<String> list, List<Map<String, String>> fieldValues, String rowName) {
        int fieldValuesSize = fieldValues.size();
        for (int i = 0; i < list.size(); i++) {
            Map<String, String> map = Maps.newHashMap();
            map.put("index", (i + fieldValuesSize) + "");
            if (StringUtils.isNotBlank(rowName)) {
                map.put("0", rowName.split(",")[i + fieldValuesSize]);
            }
            if (null != list.get(i)) {
                String[] strArr = list.get(i).split(",");
                for (int j = 0; j < strArr.length; j++) {
                    map.put((j + (StringUtils.isNotBlank(rowName) ? 1 : 0)) + "", strArr[j]);
                }
                fieldValues.add(map);
            }
        }
    }

    //列名
    public List<Map<String, String>> buildFieldName(String columnName) {
        List<Map<String, String>> list = Lists.newArrayList();
        String[] strArr = columnName.split(",");
        for (int i = 0; i < strArr.length; i++) {
            Map<String, String> map = Maps.newHashMap();
            map.put("title", strArr[i]);
            map.put("key", i + "");
            map.put("dataIndex", i + "");
            list.add(map);
        }
        return list;
    }

    private List<String> queryStringList(String sql) {
        return jdbcTemplate.queryForList(sql, String.class);
    }
}

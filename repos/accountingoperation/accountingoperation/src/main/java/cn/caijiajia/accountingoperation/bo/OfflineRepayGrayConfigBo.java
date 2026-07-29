package cn.caijiajia.accountingoperation.bo;

import com.google.common.collect.Maps;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class OfflineRepayGrayConfigBo {
    private Map<String,List<String>> assetBank = Maps.newHashMap();
}

package cn.caijiajia.accountingoperation.excel;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class ExSheetClass {
    private ExSheet sheet;
    private Class<? extends ExData> clazz;
    private List<ExColumnField> columnFields;

}

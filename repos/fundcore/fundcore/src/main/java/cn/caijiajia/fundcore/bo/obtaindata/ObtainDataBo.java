package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 体系取数BO
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 11:56
 * @Version 1.0
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObtainDataBo implements IBankAware {

    /**
     * 资方
     */
    private String bank;

    /**
     * 业务类型
     */
    private ObtainTypeEnum obtainType;

    /**
     * 取数模板ID和参数key值
     */
    private List<TemplateAndParamKey> tmplAndParamKey;

    /**
     * 当前执行的体系取数模板
     */
    private TemplateAndParamKey curTmpl;

    /**
     * 取数参数
     * <p>
     * 体系取数服务需要的参数
     */
    private Map<String, Object> params;

    /**
     * 获取到的取数内容
     */
    private JSONObject data;

}

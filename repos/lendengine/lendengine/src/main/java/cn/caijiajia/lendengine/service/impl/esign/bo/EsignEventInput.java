package cn.caijiajia.lendengine.service.impl.esign.bo;

import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author handian
 * @Date 2021/12/10 15:18
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsignEventInput {

    private String bizSerial;

    private String orderNo;

    private UserAccTypeCode userAccTypeCode;

    private String lendSource;

    private String bizType;


}

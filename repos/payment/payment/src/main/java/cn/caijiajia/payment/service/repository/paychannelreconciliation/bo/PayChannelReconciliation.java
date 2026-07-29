package cn.caijiajia.payment.service.repository.paychannelreconciliation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2019-08-13 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayChannelReconciliation {

    private Long etlId;

    private String payCha;

    private String merId;

    private String traTyp;

    private String merSer;

    private String chaInnSer;

    private String traSta;

    private Long amo;

    private Long actAmo;

    private Date merDat;

    private Date setTim;

    private Long fee;

    private String extFie;

    private Date deaTim;

    private Date etlCrtTim;

    private Date etlUpdTim;

    private String oriDat;
}

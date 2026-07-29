package cn.caijiajia.payment.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author GengZhuozhuo
 * @date 2020-08-03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransDo extends PaymentTransInfo {

    private Date createdAt;

    private Date updatedAt;

    private Date finishAt;

}

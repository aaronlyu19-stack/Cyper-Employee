package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:39
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmLendByTelResp {

   private String respCode;

   private String respMsg;

}

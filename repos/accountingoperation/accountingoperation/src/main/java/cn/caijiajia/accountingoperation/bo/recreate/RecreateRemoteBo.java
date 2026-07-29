package cn.caijiajia.accountingoperation.bo.recreate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author yuyizhao
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RecreateRemoteBo {
    private boolean success;
    private String message;
}

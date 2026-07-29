package cn.caijiajia.payment.service.middleware.localhttp.dto;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/9/24
 */
@Data
public class FormEntity {

    private String key;

    private String value;

    public static FormEntity of(String key, String value) {
        FormEntity self = new FormEntity();
        self.key = key;
        self.value = value;
        return self;
    }
}

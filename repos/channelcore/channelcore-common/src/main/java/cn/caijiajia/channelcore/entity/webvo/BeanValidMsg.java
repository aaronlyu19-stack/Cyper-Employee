package cn.caijiajia.channelcore.entity.webvo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BeanValidMsg {

    private String field;

    private String desc;
}

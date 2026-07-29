package cn.caijiajia.lendengine.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventMaxFailedTimesMsg {

    private String eventNo;

    private String eventType;

    private String sender;

    private String uid;
}

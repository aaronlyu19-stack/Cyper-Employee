package cn.caijiajia.lendengine.lendfront.domain;

import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessNode {
	private String nodeId;
	private String nodeDesc;
	private LocalDateTime startDateTime;
	private LocalDateTime endDateTime;
}

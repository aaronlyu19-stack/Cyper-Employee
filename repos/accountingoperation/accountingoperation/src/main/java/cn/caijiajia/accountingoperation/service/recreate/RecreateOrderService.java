package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.common.bo.RecreateOrderApproveDetailBo;
import cn.caijiajia.accountingoperation.common.bo.RecreateOrderDetailBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateProcessEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.RecreateOrderApproveDetailReq;
import cn.caijiajia.accountingoperation.common.req.RecreateOrderWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderApproveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderProcessInfoResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.PipelineProcessInfo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.PipelineCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecreateOrderService {
	@Autowired
	private RecreateOrderSnapshotRepository recreateOrderSnapshotRepository;

	@Autowired
	private RecreateTicketRepository recreateTicketRepository;

	@Autowired
	private PipelineCommonService pipelineCommonService;

	public RecreateOrderWorkOrderDetailResp getRecreateOrderWorkOrderDetail(RecreateOrderWorkOrderDetailReq recreateOrderWorkOrderDetailReq) {
		RecreateOrderWorkOrderDetailResp recreateOrderWorkOrderDetailResp = new RecreateOrderWorkOrderDetailResp();
		List<RecreateOrderSnapshot> recreateOrderSnapshots = null;
		if(StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getOrderNo())){
			recreateOrderSnapshots = recreateOrderSnapshotRepository.queryWith(recreateOrderWorkOrderDetailReq);
			if(CollectionUtils.isEmpty(recreateOrderSnapshots)){
				return recreateOrderWorkOrderDetailResp;
			}
		}

		List<String> taskNos = new ArrayList<>();
		if (CollectionUtils.isNotEmpty(recreateOrderSnapshots)) {
			taskNos = recreateOrderSnapshots.stream().map(RecreateOrderSnapshot::getRecreateNo).collect(Collectors.toList());
		}

		List<RecreateTicket> recreateTickets = recreateTicketRepository.queryWith(recreateOrderWorkOrderDetailReq, taskNos);
		if (CollectionUtils.isEmpty(recreateTickets)) {
			return recreateOrderWorkOrderDetailResp;
		}
		List<RecreateOrderDetailBo> recreateOrderDetailBos = Lists.newArrayList();
		recreateTickets.forEach(v -> {
			RecreateOrderDetailBo recreateOrderDetailBo = RecreateOrderDetailBo
					.builder()
					.taskNo(v.getRecreateNo())
					.taskStatus(WorkOrderStatusEnum.getEnumByBizName(v.getStatus()) == null?v.getStatus():WorkOrderStatusEnum.getEnumByBizName(v.getStatus()).getName())
					.assetId(v.getAssetId())
					.auditBy(v.getAuditBy())
					.submitBy(v.getSubmitBy())
					.build();

			if (!Objects.isNull(v.getAuditTime())) {
				recreateOrderDetailBo.setAuditTime(DateUtil.convert2Str(v.getAuditTime(), Constants.FORMATE2));
			}
			if (!Objects.isNull(v.getSubmitTime())) {
				recreateOrderDetailBo.setSubmitTime(DateUtil.convert2Str(v.getSubmitTime(), Constants.FORMATE2));
			}


			List<RecreateOrderDetailResp.OrderDetail> orderDetails = buildOrderDetail(v.getRecreateNo());
			recreateOrderDetailBo.setRecreateNo(v.getRecreateNo());
			if (CollectionUtils.isNotEmpty(orderDetails)) {
				int sum = orderDetails.stream().mapToInt(RecreateOrderDetailResp.OrderDetail::getPrinciple).sum();
				recreateOrderDetailBo.setTotalAmount(sum);
			} else {
				recreateOrderDetailBo.setTotalAmount(0);
			}
			recreateOrderDetailBo.setTotalOrderNos(orderDetails.size());
			recreateOrderDetailBos.add(recreateOrderDetailBo);
		});
		if (CollectionUtils.isNotEmpty(recreateOrderDetailBos)) {
			recreateOrderWorkOrderDetailResp.setRecreateOrderDetailList(recreateOrderDetailBos);
		}
		return recreateOrderWorkOrderDetailResp;
	}


	public RecreateOrderDetailResp getRecreateOrderDetailInfo(String recreateNo){
		RecreateOrderDetailResp recreateOrderDetailResp = new RecreateOrderDetailResp();

		List<RecreateOrderDetailResp.OrderDetail> orderDetails = buildOrderDetail(recreateNo);
		if (CollectionUtils.isNotEmpty(orderDetails)) {
			recreateOrderDetailResp.setOrderDetailList(orderDetails);
		}
		return recreateOrderDetailResp;

	}

	public RecreateOrderProcessInfoResp getRecreateProcessInfo(String orderSnapshotNo){
		RecreateOrderProcessInfoResp processInfoResp = new RecreateOrderProcessInfoResp();

		List<RecreateOrderProcessInfoResp.PipelineProcessDetail> pipelineProcessDetails = buildPipelineProcessInfo(Arrays.asList(orderSnapshotNo));

		if(CollectionUtils.isNotEmpty(pipelineProcessDetails)){
			processInfoResp.setPipelineProcessDetails(pipelineProcessDetails);
		}
		return processInfoResp;

	}

	private List<RecreateOrderDetailResp.OrderDetail> buildOrderDetail(String recreateNo) {
		List<RecreateOrderDetailResp.OrderDetail> orderDetails = Lists.newArrayList();
		if(StringUtils.isBlank(recreateNo)){
			return orderDetails;
		}

		if (StringUtils.isNotBlank(recreateNo)) {
			List<RecreateOrderSnapshot> recreateOrderSnapshots = recreateOrderSnapshotRepository.queryWithRecreateNo(recreateNo);

			if (CollectionUtils.isEmpty(recreateOrderSnapshots)) {
				return orderDetails;
			}
			for (RecreateOrderSnapshot snapshot : recreateOrderSnapshots) {
				RecreateOrderDetailResp.OrderDetail orderDetail = RecreateOrderDetailResp.OrderDetail.builder()
						.dockingOrderNo(snapshot.getDockingOrderNo())
						.loanOrderNo(snapshot.getLoanOrderNo())
						.assetId(snapshot.getDockingAssetId())
						.principle(snapshot.getDockingTotalPrinciple())
						.loanOrderStatus(snapshot.getOrderStatus())
						.dockingOrderStatus(snapshot.getDockingOrderStatus())
						.dealWithStatus(snapshot.getStatus())
						.orderSnapshotNo(snapshot.getOrderSnapshotNo())
						.loanNewOrderNo(snapshot.getLoanNewOrderNo())
						.build();
				orderDetails.add(orderDetail);
			}
		}
		return orderDetails;
	}

	private List<RecreateOrderProcessInfoResp.PipelineProcessDetail> buildPipelineProcessInfo(List<String> orderSnapshotNos) {
		List<RecreateOrderProcessInfoResp.PipelineProcessDetail> pipelineProcessDetails = Lists.newArrayList();
		List<PipelineProcessInfo> pipelineProcessInfos = pipelineCommonService.queryWithTaskNos(orderSnapshotNos);
		if (CollectionUtils.isNotEmpty(pipelineProcessInfos)) {
			pipelineProcessInfos.forEach(v -> {
				RecreateOrderProcessInfoResp.PipelineProcessDetail pipelineProcessDetail = new RecreateOrderProcessInfoResp.PipelineProcessDetail();
				pipelineProcessDetail.setTaskSerial(v.getTaskSerial());
				pipelineProcessDetail.setProcessStatus(v.getExecStatus());
				pipelineProcessDetail.setMessage("");
				pipelineProcessDetail.setStep(v.getOrder());
				pipelineProcessDetail.setStepName(RecreateProcessEnum.getEnumByCode(v.getName())== null?v.getName():RecreateProcessEnum.getEnumByCode(v.getName()).getBizName());
				pipelineProcessDetail.setStartTime(DateUtil.convert2Str(v.getCreatedAt(), Constants.FORMATE2));
				if(v.getExecStatus().equals(PipelineExecStatus.DONE.name())){
					pipelineProcessDetail.setEndTime(DateUtil.convert2Str(v.getUpdatedAt(), Constants.FORMATE2));
				}
				pipelineProcessDetails.add(pipelineProcessDetail);
			});
			pipelineProcessDetails.stream().sorted(Comparator.comparing(RecreateOrderProcessInfoResp.PipelineProcessDetail::getStep));
		}
		return pipelineProcessDetails;
	}

	public RecreateOrderApproveDetailResp getRecreateOrderApproveDetail(RecreateOrderApproveDetailReq recreateOrderApproveDetailReq) {
		RecreateTicket recreateTicket = recreateTicketRepository.queryWithAuditNo(recreateOrderApproveDetailReq.getAuditNo());
		if (Objects.isNull(recreateTicket)) {
			throw new CjjClientException(12001, "工单号不存在，请联系相关开发人员或者重新发单");
		}
		RecreateOrderApproveDetailResp recreateOrderApproveDetailResp = new RecreateOrderApproveDetailResp();
		List<RecreateOrderSnapshot> recreateOrderSnapshots = recreateOrderSnapshotRepository.queryWithRecreateNo(recreateTicket.getRecreateNo());
		if (CollectionUtils.isEmpty(recreateOrderSnapshots)) {
			return recreateOrderApproveDetailResp;
		}
		List<RecreateOrderApproveDetailBo> recreateOrderApproveDetailBos = Lists.newArrayList();
		Integer totalAmount = 0;
		for (RecreateOrderSnapshot v : recreateOrderSnapshots) {
			RecreateOrderApproveDetailBo recreateOrderApproveDetailBo = RecreateOrderApproveDetailBo
					.builder()
					.dockingOrderNo(v.getDockingOrderNo())
					.assetId(v.getDockingAssetId())
					.bank(v.getDockingBank())
					.customerName(v.getName())
					.uid(v.getUid())
					.principle(v.getDockingTotalPrinciple())
					.loanStatus(v.getOrderStatus())
					.dockingStatus(v.getDockingOrderStatus())
					.routeLendStatus(v.getLendStatus())
					.routeLendBank(v.getBank())
					.build();
			totalAmount += v.getDockingTotalPrinciple();
			recreateOrderApproveDetailBos.add(recreateOrderApproveDetailBo);
		}
		if (CollectionUtils.isNotEmpty(recreateOrderApproveDetailBos)) {
			recreateOrderApproveDetailResp.setRecreateOrderApproveDetailBos(recreateOrderApproveDetailBos);
			recreateOrderApproveDetailResp.setTotalCount(recreateOrderApproveDetailBos.size());
			recreateOrderApproveDetailResp.setTotalAmount(totalAmount);
		}
		return recreateOrderApproveDetailResp;
	}
}

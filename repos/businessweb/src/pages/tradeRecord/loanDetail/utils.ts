export const getRepayTargetStage = (stageList = [], repayPlanInfoItem = []) => {
  // 遍历分期计划 找到最前面的在待还数组里的一期就结束
  const targetStage = repayPlanInfoItem?.find((stage) => {
    return (
      stageList?.findIndex((exedStage) => {
        return stage?.stagePlanNo === exedStage;
      }) > -1
    );
  });
  return targetStage?.stagePlanNo;
};

const parseDate = (dateString: string) => {
  const parts = dateString.split('.');
  if (parts.length !== 3) {
    throw new Error('Invalid date format');
  }
  const year = parseInt(parts[0], 10);
  const month = `0${parseInt(parts[1], 10)}`.slice(-2);
  const day = `0${parseInt(parts[2], 10)}`.slice(-2);
  return [year, `${month}.${day}`];
};
export const computeDate = (dateStr: string, index: number, allInfo: any) => {
  if (index === 0) {
    return dateStr;
  } else {
    // 判断前一个日期的年份是不是和当前一样，一样则隐藏年份
    const preItem = allInfo?.[index - 1];
    const { repayDate } = preItem || {};
    try {
      const [year, date] = parseDate(dateStr);
      const [preYear] = parseDate(repayDate);
      if (year === preYear) {
        return date;
      }
    } catch (error) {
      return dateStr;
    }
  }
  return dateStr;
};

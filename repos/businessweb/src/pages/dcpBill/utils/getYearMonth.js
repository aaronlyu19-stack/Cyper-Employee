// 获取月份字符串
export const getYearMonth = (year, month) => {
  const date = new Date();
  let thisYear = year !== undefined ? year : date.getFullYear();
  let thisMonth = month !== undefined ? month : date.getMonth() + 1;
  thisYear = thisYear.toString().padStart(4, '0');
  thisMonth = thisMonth.toString().padStart(2, '0');
  return [`${thisYear}${thisMonth}`, { year: thisYear, month: thisMonth }];
};

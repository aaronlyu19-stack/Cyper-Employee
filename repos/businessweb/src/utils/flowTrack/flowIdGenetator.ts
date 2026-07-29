const FLOW_ID_PREFIX = 'TQJQ';
const RANDOM_CHAR_POOL = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';

const formatTimestamp = (date: Date): string => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');

  return `${year}${month}${day}${hours}${minutes}${seconds}`;
};

const generateRandomSegment = (length: number): string => {
  let result = '';

  for (let i = 0; i < length; i += 1) {
    const index = Math.floor(Math.random() * RANDOM_CHAR_POOL.length);
    result += RANDOM_CHAR_POOL[index];
  }

  return result;
};

/**
 * 生成唯一的流程追踪ID
 * 格式: TQJQ_20260226120000_A1B2C3
 */
export const generateFlowId = (): string => {
  const timestamp = formatTimestamp(new Date());
  const randomSegment = generateRandomSegment(6);

  return `${FLOW_ID_PREFIX}_${timestamp}_${randomSegment}`;
};

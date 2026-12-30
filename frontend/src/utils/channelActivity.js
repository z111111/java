export const CHANNEL_TYPES = [
  { key: 'all', label: '全部' },
  { key: 'profit', label: '分利活动' },
  { key: 'bc', label: 'BC联动活动' },
  { key: 'reverse', label: '反向活动' }
];

export function channelTypeLabel(type) {
  const item = CHANNEL_TYPES.find(item => item.key === type);
  return item ? item.label : '渠道活动';
}

export function channelStatusLabel(status) {
  return { upcoming: '未开始', ongoing: '进行中', ended: '已结束' }[status] || '';
}

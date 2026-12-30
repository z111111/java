import request from '@/utils/request';

export function getChannelActivities(params) {
  return request.get('/channel-activities', { params });
}

export function getChannelActivity(id) {
  return request.get('/channel-activities/' + encodeURIComponent(id));
}

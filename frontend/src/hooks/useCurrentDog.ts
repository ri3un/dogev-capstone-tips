import { dogApi } from '../api/endpoints'
import type { Dog } from '../api/types'
import { useDogStore } from '../stores/dogStore'
import { useApi } from './useApi'

/** 지금 보고 있는 반려견. 고른 반려견은 dogStore(전역)에 두어 한 화면에서 바꾸면 모든 화면이 따라감 */
export function useCurrentDog() {
  const { data: dogs, loading, error, reload } = useApi(() => dogApi.list(), [])
  const selected = useDogStore((s) => s.selectedDogId)
  const select = useDogStore((s) => s.select)
  // 고른 반려견이 목록에 없으면(삭제·그룹 이동) 첫 번째 반려견으로
  const dog: Dog | undefined = dogs?.find((d) => d.id === selected) ?? dogs?.[0]
  return { dog, dogs: dogs ?? [], loading, error, reload, select }
}

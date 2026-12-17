import { create } from 'zustand'

const KEY = 'dogId'

type DogStore = {
  selectedDogId: number | null
  select: (id: number) => void
  clear: () => void
}

/** 지금 고른 반려견 id (모든 화면 공용). 새로고침해도 유지되게 localStorage 'dogId'에 같이 저장 */
export const useDogStore = create<DogStore>((set) => ({
  selectedDogId: Number(localStorage.getItem(KEY)) || null,
  select: (id) => {
    localStorage.setItem(KEY, String(id))
    set({ selectedDogId: id })
  },
  clear: () => {
    localStorage.removeItem(KEY)
    set({ selectedDogId: null })
  },
}))

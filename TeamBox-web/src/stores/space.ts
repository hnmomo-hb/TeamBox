import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { SpaceInfo, SpaceCreateData } from '@/types/space'
import { getMySpaces, createSpace as createSpaceApi, getSpaceDetail } from '@/api/space'

export type { SpaceInfo, SpaceCreateData }

export const useSpaceStore = defineStore('space', () => {
  const spaces = ref<SpaceInfo[]>([])
  const currentSpace = ref<SpaceInfo | null>(null)
  const loading = ref(false)

  async function fetchSpaces() {
    loading.value = true
    try {
      spaces.value = await getMySpaces()
    } finally {
      loading.value = false
    }
  }

  async function createSpace(data: SpaceCreateData) {
    const space = await createSpaceApi(data)
    spaces.value.unshift(space)
    return space
  }

  async function loadCurrentSpace(id: number) {
    loading.value = true
    try {
      currentSpace.value = await getSpaceDetail(id)
    } finally {
      loading.value = false
    }
  }

  function setCurrentSpace(space: SpaceInfo | null) {
    currentSpace.value = space
  }

  return { spaces, currentSpace, loading, fetchSpaces, createSpace, loadCurrentSpace, setCurrentSpace }
})

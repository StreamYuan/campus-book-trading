import { createStore } from 'vuex'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api'

const store = createStore({
  state: {
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    isLoggedIn: !!localStorage.getItem('token')
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      state.isLoggedIn = !!token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
      if (userInfo) {
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
      } else {
        localStorage.removeItem('userInfo')
      }
    },
    LOGOUT(state) {
      state.token = ''
      state.userInfo = {}
      state.isLoggedIn = false
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  },
  actions: {
    async login({ commit }, credentials) {
      const res = await loginApi(credentials)
      const userData = res.data
      commit('SET_TOKEN', userData.token)
      commit('SET_USER_INFO', userData)
      return res
    },
    async getUserInfo({ commit }) {
      const res = await getUserInfoApi()
      commit('SET_USER_INFO', res.data)
      return res
    },
    logout({ commit }) {
      commit('LOGOUT')
    }
  },
  getters: {
    isAdmin(state) {
      return state.userInfo && state.userInfo.role === 1
    },
    userId(state) {
      return state.userInfo && state.userInfo.id
    }
  }
})

export default store

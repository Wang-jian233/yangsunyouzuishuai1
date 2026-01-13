<template>
  <div id="app">
    <SiteHeader />
    <router-view/>
    <SiteFooter />
  </div>
</template>

<script>
import SiteHeader from './components/layout/Header.vue'
import SiteFooter from './components/layout/Footer.vue'

export default {
  name: 'App',
  components: {
    SiteHeader,
    SiteFooter
  }
}
</script>

<style>
#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 0;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.router-view {
  flex: 1;
}
</style>

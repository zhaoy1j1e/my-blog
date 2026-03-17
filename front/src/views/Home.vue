<script setup>
import Navbar from '../components/Navbar.vue'
import Banner from '../components/Banner.vue'
import Carousel from '../components/Carousel.vue'
import DailyRecommend from '../components/DailyRecommend.vue'
import LatestNews from '../components/LatestNews.vue'
import Footer from '../components/Footer.vue'
</script>

<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900 transition-colors duration-300">
    <Navbar />
    <Banner />
    <Carousel />
    <DailyRecommend />
    <LatestNews />
    <Footer />
  </div>
</template>

<style scoped>
</style>

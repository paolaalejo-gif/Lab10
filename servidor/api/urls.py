from django.urls import path, include
from rest_framework.routers import DefaultRouter
from .views import MedicamentoViewSet, SerieViewSet
router = DefaultRouter(trailing_slash=False)
router.register(r'serie', SerieViewSet)
router.register(r'medicamentos', MedicamentoViewSet)

urlpatterns = [
    path('', include(router.urls)),
]

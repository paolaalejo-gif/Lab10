from rest_framework import viewsets
from .models import Medicamento, Serie
from .serializers import MedicamentoSerializer, SerieSerializer
class SerieViewSet(viewsets.ModelViewSet):
    queryset = Serie.objects.all()
    serializer_class = SerieSerializer

class MedicamentoViewSet(viewsets.ModelViewSet):
    queryset = Medicamento.objects.order_by('id')
    serializer_class = MedicamentoSerializer

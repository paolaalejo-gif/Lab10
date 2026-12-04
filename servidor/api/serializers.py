from rest_framework import serializers
from .models import Medicamento, Serie
class SerieSerializer(serializers.ModelSerializer):
    class Meta:
        model = Serie
        fields = '__all__'

class MedicamentoSerializer(serializers.ModelSerializer):
    cantidad = serializers.IntegerField(min_value=0, max_value=2147483647)

    class Meta:
        model = Medicamento
        fields = ('id', 'nombre', 'presentacion', 'cantidad', 'ubicacion')

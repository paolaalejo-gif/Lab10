from django.db import models
class Serie(models.Model):
    name = models.CharField(max_length=100)
    release_date = models.DateField()
    rating = models.IntegerField()
    category = models.CharField(max_length=100)

class Medicamento(models.Model):
    nombre = models.CharField(max_length=100)
    presentacion = models.CharField(max_length=100)
    cantidad = models.PositiveIntegerField()
    ubicacion = models.CharField(max_length=100)

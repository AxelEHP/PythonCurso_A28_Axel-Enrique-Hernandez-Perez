"""Ejercicio Sesión 1: catálogo de productos y cálculo de costo.

Autor: Axel Hernandez
"""

productos: list[dict[str, str | int | bool]] = [
    {"nombre": "Mouse", "precio": 100, "disponible": True},
    {"nombre": "Touchpad", "precio": 300, "disponible": False},
    {"nombre": "Auriculares", "precio": 500, "disponible": True},
]

print("Catálogo de Axel Hernandez - Productos disponibles:")
for producto in productos:
    if producto["disponible"]:
        print(f"- {producto['nombre']}: ${producto['precio']}")

costo_total = int(productos[0]["precio"]) * 2
print(
    f"\nCosto de 2 unidades de {productos[0]['nombre']}: ${costo_total}"
)

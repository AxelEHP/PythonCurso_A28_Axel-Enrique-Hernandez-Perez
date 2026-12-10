"""Ejercicio Sesión 2: cálculo de precio con IVA e inferencia de tipos.

Autor: Axel Hernandez
"""


def calcular_total(precio: float, tasa_iva: float = 0.16) -> float:
    """Calcula el precio final aplicando el porcentaje de IVA."""
    return round(precio * (1 + tasa_iva), 2)


if __name__ == "__main__":
    precio = 100
    total = calcular_total(precio)

    print("Precio base:", precio)
    print("Total con IVA:", total)
    print("Tipos inferidos:", type(precio), type(total))

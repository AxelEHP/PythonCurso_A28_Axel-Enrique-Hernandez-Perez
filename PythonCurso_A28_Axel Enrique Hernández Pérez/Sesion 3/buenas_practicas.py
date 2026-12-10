"""Ejemplo de buenas prácticas PEP 8 (Sesión 3).

Autor: Axel Hernandez
"""


class Producto:
    """Representa un producto simple aplicando PEP 8."""

    def __init__(self, nombre: str, precio: float) -> None:
        self.nombre = nombre
        self.precio = precio

    def calcular_total(self, cantidad: int) -> float:
        """Calcula el importe total para una cantidad dada."""
        return self.precio * cantidad


def formatear_ticket(
    producto: Producto,
    cantidad: int,
    cliente: str = "Axel Hernandez",
) -> str:
    """Genera una línea de resumen legible para el producto."""
    total = producto.calcular_total(cantidad)
    return f"Cliente: {cliente} | {cantidad} x {producto.nombre} = ${total:.2f}"


if __name__ == "__main__":
    articulo = Producto("Teclado", 450.0)
    print(formatear_ticket(articulo, 2))

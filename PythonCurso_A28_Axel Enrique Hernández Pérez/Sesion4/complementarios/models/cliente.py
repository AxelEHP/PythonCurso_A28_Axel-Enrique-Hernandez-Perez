"""Modelo Cliente para ejemplo de pruebas unitarias con pytest (Sesión 4).

Autor: Axel Hernandez
"""


class Cliente:
    """Representa un cliente con nombre y correo electrónico."""

    def __init__(self, nombre: str, correo: str) -> None:
        self.nombre = nombre.strip()
        self.correo = correo.strip()

    def validar_email(self) -> bool:
        """Verifica que el correo tenga un formato básico válido."""
        if not self.correo or " " in self.correo:
            return False
        if self.correo.count("@") != 1:
            return False

        usuario, dominio = self.correo.split("@")
        if not usuario or "." not in dominio:
            return False

        partes_dominio = dominio.split(".")
        return all(bool(parte) for parte in partes_dominio)

    def saludar(self) -> str:
        """Genera un mensaje de bienvenida para el cliente."""
        return f"Bienvenido, {self.nombre} ({self.correo})"

    def __str__(self) -> str:
        estado = "válido" if self.validar_email() else "inválido"
        return f"Cliente({self.nombre} <{self.correo}>, correo {estado})"


if __name__ == "__main__":
    for nombre, correo in [
        ("Axel Hernandez", "axel.hernandez@mail.com"),
        ("Ana", "ana@mail.com"),
        ("Luis", "sin_arroba.com"),
    ]:
        cliente = Cliente(nombre, correo)
        print(f"{cliente} -> {cliente.validar_email()}")

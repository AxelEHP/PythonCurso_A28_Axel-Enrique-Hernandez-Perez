# Curso Python - Ejemplos y Ejercicios por Sesión

**Autor:** Axel Hernandez

Repositorio organizado por sesiones con scripts en Python puro (`.py`),
ejercicios prácticos y pruebas unitarias.

- **Sesión 1 (`Sesion 1/`):** fundamentos del lenguaje (`variables.py`,
  `operadores.py`, `mutables_e_inmutables.py`, `condicionales.py`,
  `ternarios.py`, `bucles.py`, `bucles_avanzados.py`, `compresiones.py`,
  `productos.py` y punto de entrada `main.py`).
- **Sesión 2 (`Sesion 2/`):** funciones y optimización (`funciones.py`,
  `funciones_avanzadas.py`, `lambdas.py`, `decoradores.py`, `generadores.py`,
  `iva.py`, `decorador.py`, `leer_logs.py`, `logs.log` y `main.py`).
- **Sesión 3 (`Sesion 3/`):** buenas prácticas PEP 8 (`buenas_practicas.py`),
  paquetes, módulos, consumo de API y pruebas unitarias (`poke_api/` con
  `requests` y `colorama`).
- **Sesión 4 (`Sesion4/`):** pruebas unitarias con `pytest`, fixtures,
  protocolos, mocks e inyección de dependencias con `dependency-injector`:
  - `unitarias/` (`src/ejercicios.py`, `src/tienda.py`,
    `src/ejercicios_inyeccion.py`, `tests/`, `main.py` y `requirements.txt`).
  - `complementarios/` (`models/cliente.py`, `tests/test_cliente.py`,
    `inyeccion/` y `ejemplo_contenedor.py`).
- **Sesión 5 (`Sesion 5/`):** carpeta preparada para la próxima sesión.

---

## Requisitos

- **Python 3.10+** (probado con el entorno virtual en `venv/`, Python 3.14).
- Dependencias en `requirements.txt`:
  - `colorama` — salida con colores en consola.
  - `dependency-injector` — contenedor de inyección de dependencias.
  - `pytest` — ejecución de pruebas unitarias.
  - `requests` — peticiones HTTP para `poke_api`.

## Uso rápido

```powershell
# Activar el entorno virtual (Windows PowerShell)
.\venv\Scripts\Activate.ps1

# Instalar dependencias (si hace falta)
pip install -r requirements.txt

# Ejecutar todas las pruebas unitarias
pytest
```

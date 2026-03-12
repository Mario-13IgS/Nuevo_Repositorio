import tkinter as tk
from tkinter import ttk, scrolledtext, messagebox, filedialog
import subprocess


class CompiladorTkinter:

    def __init__(self):

        self.ventana = tk.Tk()
        self.ventana.title("Compilador JVLang")
        self.ventana.geometry("1300x750")
        self.ventana.configure(bg='#1e1e1e')

        self.ruta_actual = None

        self.crear_menu()
        self.crear_toolbar()
        self.crear_editor()
        self.crear_resultados()
        self.crear_statusbar()

    def crear_menu(self):

        menubar = tk.Menu(self.ventana)
        self.ventana.config(menu=menubar)

        archivo_menu = tk.Menu(menubar, tearoff=0)
        menubar.add_cascade(label="Archivo", menu=archivo_menu)

        archivo_menu.add_command(label="Nuevo", command=self.nuevo_archivo)
        archivo_menu.add_command(label="Abrir", command=self.abrir_archivo)
        archivo_menu.add_command(label="Guardar", command=self.guardar_archivo)
        archivo_menu.add_command(label="Guardar como", command=self.guardar_como)
        archivo_menu.add_separator()
        archivo_menu.add_command(label="Salir", command=self.ventana.quit)

        compilar_menu = tk.Menu(menubar, tearoff=0)
        menubar.add_cascade(label="Compilar", menu=compilar_menu)

        compilar_menu.add_command(label="Compilar", command=self.compilar)
        compilar_menu.add_command(label="Ejecutar", command=self.ejecutar_programa)

    def crear_toolbar(self):

        toolbar = tk.Frame(self.ventana, bg='#2d2d30', height=40)
        toolbar.pack(side=tk.TOP, fill=tk.X)

        tk.Button(toolbar, text="▶ Compilar",
                  command=self.compilar,
                  bg='#0e639c', fg='white').pack(side=tk.LEFT, padx=5, pady=5)

        tk.Button(toolbar, text="🚀 Ejecutar",
                  command=self.ejecutar_programa,
                  bg='#107c10', fg='white').pack(side=tk.LEFT, padx=5, pady=5)

    def crear_editor(self):

        editor_frame = tk.Frame(self.ventana, bg='#252526')
        editor_frame.pack(side=tk.LEFT, fill=tk.BOTH, expand=True, padx=5, pady=5)

        tk.Label(editor_frame, text="EDITOR",
                 bg='#252526', fg='white').pack(anchor=tk.W)

        self.editor = scrolledtext.ScrolledText(
            editor_frame,
            wrap=tk.NONE,
            font=('Consolas', 11),
            bg='#1e1e1e',
            fg='#d4d4d4',
            insertbackground='white'
        )

        self.editor.pack(fill=tk.BOTH, expand=True)

    def crear_resultados(self):

        results_frame = tk.Frame(self.ventana, bg='#252526')
        results_frame.pack(side=tk.RIGHT, fill=tk.BOTH, expand=True, padx=5, pady=5)

        self.notebook = ttk.Notebook(results_frame)
        self.notebook.pack(fill=tk.BOTH, expand=True)

        # SALIDA
        salida_frame = tk.Frame(self.notebook)
        self.notebook.add(salida_frame, text="Salida")

        self.output_text = scrolledtext.ScrolledText(
            salida_frame,
            font=('Consolas', 10),
            bg='#1e1e1e',
            fg='#d4d4d4'
        )
        self.output_text.pack(fill=tk.BOTH, expand=True)

        # TOKENS
        tokens_frame = tk.Frame(self.notebook)
        self.notebook.add(tokens_frame, text="Tokens")

        self.tokens_text = scrolledtext.ScrolledText(
            tokens_frame,
            font=('Consolas', 10),
            bg='#1e1e1e',
            fg='#ce9178'
        )
        self.tokens_text.pack(fill=tk.BOTH, expand=True)

        # AST
        ast_frame = tk.Frame(self.notebook)
        self.notebook.add(ast_frame, text="AST")

        self.ast_text = scrolledtext.ScrolledText(
            ast_frame,
            font=('Consolas', 10),
            bg='#1e1e1e',
            fg='#9cdcfe'
        )
        self.ast_text.pack(fill=tk.BOTH, expand=True)

    def crear_statusbar(self):

        status_bar = tk.Frame(self.ventana, bg='#007acc', height=25)
        status_bar.pack(side=tk.BOTTOM, fill=tk.X)

        self.status_label = tk.Label(
            status_bar,
            text="Listo",
            bg='#007acc',
            fg='white'
        )

        self.status_label.pack(side=tk.LEFT, padx=10)

    # -------- COMPILAR (solo revisa código) --------
    def compilar(self):

        self.tokens_text.delete('1.0', tk.END)
        self.ast_text.delete('1.0', tk.END)
        self.output_text.delete('1.0', tk.END)

        codigo = self.editor.get("1.0", tk.END)
        codigo = codigo.replace("\n", " ")

        try:

            proceso = subprocess.run(
                ["java", "CompiladorBackend", "compilar", codigo],
                capture_output=True,
                text=True
            )

            salida = proceso.stdout

            if "AST:" in salida:

                partes = salida.split("AST:")
                tokens = partes[0]
                ast = partes[1]

                self.tokens_text.insert(tk.END, tokens)
                self.ast_text.insert(tk.END, ast)

            else:
                self.tokens_text.insert(tk.END, salida)

            self.status_label.config(text="✔ Compilación correcta")

        except Exception as e:

            self.output_text.insert(tk.END, str(e))

    # -------- EJECUTAR (ejecuta el programa) --------
    def ejecutar_programa(self):

        self.output_text.delete('1.0', tk.END)

        codigo = self.editor.get("1.0", tk.END)
        codigo = codigo.replace("\n", " ")

        try:

            proceso = subprocess.run(
                ["java", "CompiladorBackend", "ejecutar", codigo],
                capture_output=True,
                text=True
            )

            self.output_text.insert(tk.END, proceso.stdout)

            self.status_label.config(text="🚀 Programa ejecutado")

        except Exception as e:

            self.output_text.insert(tk.END, str(e))

    def nuevo_archivo(self):

        self.editor.delete('1.0', tk.END)
        self.ruta_actual = None

    def abrir_archivo(self):

        archivo = filedialog.askopenfilename()

        if archivo:

            with open(archivo, 'r', encoding='utf-8') as f:
                self.editor.delete('1.0', tk.END)
                self.editor.insert('1.0', f.read())

            self.ruta_actual = archivo

    def guardar_archivo(self):

        if self.ruta_actual:

            with open(self.ruta_actual, 'w', encoding='utf-8') as f:
                f.write(self.editor.get('1.0', tk.END))
        else:
            self.guardar_como()

    def guardar_como(self):

        archivo = filedialog.asksaveasfilename(defaultextension=".jvl")

        if archivo:

            with open(archivo, 'w', encoding='utf-8') as f:
                f.write(self.editor.get('1.0', tk.END))

            self.ruta_actual = archivo

    def ejecutar(self):

        self.ventana.mainloop()


if __name__ == "__main__":

    app = CompiladorTkinter()
    app.ejecutar()
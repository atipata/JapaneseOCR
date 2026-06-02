param(
    [Parameter(Mandatory = $true)]
    [int] $Modifiers,

    [Parameter(Mandatory = $true)]
    [int] $KeyCode,

    [int] $Id = 1979
)

Add-Type -AssemblyName System.Windows.Forms

$source = @"
using System;
using System.ComponentModel;
using System.Runtime.InteropServices;
using System.Windows.Forms;

namespace JapaneseOcrHotkey
{
    public sealed class HotkeyWindow : NativeWindow, IDisposable
    {
        private const int WM_HOTKEY = 0x0312;
        private readonly int id;

        [DllImport("user32.dll", SetLastError = true)]
        private static extern bool RegisterHotKey(IntPtr hWnd, int id, uint fsModifiers, uint vk);

        [DllImport("user32.dll", SetLastError = true)]
        private static extern bool UnregisterHotKey(IntPtr hWnd, int id);

        public HotkeyWindow(int id, uint modifiers, uint keyCode)
        {
            this.id = id;
            CreateHandle(new CreateParams());
            if (!RegisterHotKey(Handle, id, modifiers, keyCode))
            {
                throw new Win32Exception(Marshal.GetLastWin32Error());
            }
        }

        protected override void WndProc(ref Message message)
        {
            if (message.Msg == WM_HOTKEY)
            {
                Console.Out.WriteLine("TRIGGERED");
                Console.Out.Flush();
            }
            base.WndProc(ref message);
        }

        public void Dispose()
        {
            UnregisterHotKey(Handle, id);
            DestroyHandle();
        }
    }
}
"@

try {
    Add-Type -TypeDefinition $source -ReferencedAssemblies System.Windows.Forms
    $window = New-Object JapaneseOcrHotkey.HotkeyWindow($Id, [uint32] $Modifiers, [uint32] $KeyCode)
    [Console]::Out.WriteLine("READY")
    [Console]::Out.Flush()
    [System.Windows.Forms.Application]::Run()
}
catch {
    [Console]::Out.WriteLine("Global shortcut error: " + $_.Exception.Message)
    [Console]::Out.Flush()
    exit 1
}
finally {
    if ($null -ne $window) {
        $window.Dispose()
    }
}
